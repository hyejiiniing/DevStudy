package com.devstudy.service;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.devstudy.vo.NaverUserInfoVO;

@Service
public class NaverLoginService {

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final RestTemplate restTemplate;

    public NaverLoginService(
            @Value("${naver.client-id}") String clientId,
            @Value("${naver.client-secret}") String clientSecret,
            @Value("${naver.redirect-uri}") String redirectUri) {

        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        this.restTemplate = new RestTemplate(factory);
    }

    // 네이버 로그인 화면 주소 생성
    public String createLoginUrl(String state) {
        if (state == null || state.isBlank()) {
            throw new IllegalArgumentException(
                    "로그인 요청 검증값이 없습니다.");
        }

        return UriComponentsBuilder
                .fromHttpUrl("https://nid.naver.com/oauth2.0/authorize")
                .queryParam("response_type", "code")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    // 컨트롤러에서 state 검증을 마친 뒤 호출
    public NaverUserInfoVO getNaverUser(String code, String state) {
        if (code == null || code.isBlank()
                || state == null || state.isBlank()) {
            throw new IllegalArgumentException(
                    "네이버 인증 정보가 없습니다.");
        }

        String accessToken = requestAccessToken(code, state);

        return requestNaverUser(accessToken);
    }

    // 인가 코드로 액세스 토큰 발급
    private String requestAccessToken(String code, String state) {
        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED);

        headers.setAccept(
                Collections.singletonList(MediaType.APPLICATION_JSON));

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add("grant_type", "authorization_code");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("state", state);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        try {
            ResponseEntity<JsonNode> response =
                    restTemplate.postForEntity(
                            "https://nid.naver.com/oauth2.0/token",
                            request,
                            JsonNode.class);

            JsonNode json = response.getBody();

            // HTTP 요청이 성공해도 인증 오류가 담겨 있을 수 있음
            if (json == null || json.hasNonNull("error")) {
                throw new IllegalStateException(
                        "네이버 토큰 발급에 실패했습니다. "
                        + "앱 설정을 확인하고 로그인을 다시 시작해주세요.");
            }

            JsonNode token = json.path("access_token");

            if (!token.isTextual() || token.asText().isBlank()) {
                throw new IllegalStateException(
                        "네이버 응답에 액세스 토큰이 없습니다.");
            }

            return token.asText();

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "네이버 토큰 발급 실패 (HTTP "
                    + e.getRawStatusCode()
                    + "). 앱 설정을 확인해주세요.");

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "네이버 인증 서버와 통신하지 못했습니다.");
        }
    }

    // 액세스 토큰으로 회원 식별자와 닉네임 조회
    private NaverUserInfoVO requestNaverUser(String accessToken) {
        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(accessToken);
        headers.setAccept(
                Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<JsonNode> response =
                    restTemplate.exchange(
                            "https://openapi.naver.com/v1/nid/me",
                            HttpMethod.GET,
                            request,
                            JsonNode.class);

            JsonNode json = response.getBody();

            if (json == null
                    || !"00".equals(
                            json.path("resultcode").asText())) {
                throw new IllegalStateException(
                        "네이버 사용자 정보 조회에 실패했습니다.");
            }

            JsonNode profile = json.path("response");
            JsonNode idNode = profile.path("id");

            if (!idNode.isTextual()
                    || idNode.asText().isBlank()
                    || idNode.asText().length() > 64) {
                throw new IllegalStateException(
                        "네이버 회원 식별자를 확인하지 못했습니다.");
            }

            String naverId = idNode.asText();

            String name = profile.path("name").asText("").strip();
            String email = profile.path("email").asText("").strip();

            if (name.isBlank() || email.isBlank()) {
                throw new IllegalStateException(
                        "네이버 이름 또는 이메일을 받지 못했습니다. "
                        + "제공 정보 설정과 정보 제공 동의를 확인해주세요.");
            }

            return new NaverUserInfoVO(naverId, name, email);

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "네이버 사용자 조회 실패 (HTTP "
                    + e.getRawStatusCode()
                    + "). 다시 로그인해주세요.");

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "네이버 사용자 정보 서버와 통신하지 못했습니다.");
        }
    }
}
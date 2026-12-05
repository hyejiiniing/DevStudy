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
import com.devstudy.vo.KakaoUserInfoVO;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class KakaoLoginService {

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final RestTemplate restTemplate;

    public KakaoLoginService(
            @Value("${kakao.client-id}") String clientId,
            @Value("${kakao.client-secret}") String clientSecret,
            @Value("${kakao.redirect-uri}") String redirectUri) {

        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        this.restTemplate = new RestTemplate(factory);
    }

    // 카카오 로그인 주소 생성
    public String createLoginUrl(String state) {

        return UriComponentsBuilder
                .fromHttpUrl("https://kauth.kakao.com/oauth/authorize")
                .queryParam("response_type", "code")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("state", state)
                .queryParam("state", state)
                .queryParam("scope", "profile_nickname")
                .build()
                .encode()
                .toUriString();
    }

    // 인증 코드로 사용자 고유 번호 조회
    public Long getKakaoId(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "카카오 인증 코드가 없습니다.");
        }

        String accessToken = requestAccessToken(code);

        return requestKakaoId(accessToken);
    }

    // 인증 코드를 액세스 토큰으로 교환
    private String requestAccessToken(String code) {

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
        body.add("redirect_uri", redirectUri);
        body.add("code", code);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        try {
            ResponseEntity<JsonNode> response =
                    restTemplate.postForEntity(
                            "https://kauth.kakao.com/oauth/token",
                            request,
                            JsonNode.class);

            JsonNode json = response.getBody();

            JsonNode token = json == null
                    ? null : json.get("access_token");

            if (token == null
                    || !token.isTextual()
                    || token.asText().isBlank()) {
                throw new IllegalStateException(
                        "카카오 응답에 액세스 토큰이 없습니다.");
            }

            return token.asText();

        } catch (RestClientResponseException e) {
            // 토큰이나 응답 본문은 화면·로그에 출력하지 않음
            throw new IllegalStateException(
                    "카카오 토큰 발급 실패 (HTTP "
                    + e.getRawStatusCode()
                    + "). REST API 키, 시크릿, 리다이렉트 URI를 확인해주세요.");

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "카카오 인증 서버와 통신하지 못했습니다. 다시 시도해주세요.");
        }
    }

    // 액세스 토큰으로 사용자 정보 조회
    private Long requestKakaoId(String accessToken) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setAccept(
                Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<JsonNode> response =
                    restTemplate.exchange(
                            "https://kapi.kakao.com/v2/user/me",
                            HttpMethod.GET,
                            request,
                            JsonNode.class);

            JsonNode json = response.getBody();

            JsonNode id = json == null ? null : json.get("id");

            if (id == null
                    || !id.isIntegralNumber()
                    || !id.canConvertToLong()
                    || id.longValue() <= 0) {
                throw new IllegalStateException(
                        "카카오 사용자 번호를 확인하지 못했습니다.");
            }

            return id.longValue();

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "카카오 사용자 조회 실패 (HTTP "
                    + e.getRawStatusCode() + "). 다시 로그인해주세요.");

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "카카오 사용자 정보 서버와 통신하지 못했습니다.");
        }
    }
    
    public KakaoUserInfoVO getKakaoUser(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "카카오 인증 코드가 없습니다.");
        }

        String accessToken = requestAccessToken(code);
        return requestKakaoUser(accessToken);
    }

    private KakaoUserInfoVO requestKakaoUser(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setAccept(
                Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    "https://kapi.kakao.com/v2/user/me",
                    HttpMethod.GET,
                    request,
                    JsonNode.class);

            JsonNode body = response.getBody();

            if (body == null) {
                throw new IllegalStateException(
                        "카카오 사용자 정보를 받지 못했습니다.");
            }

            JsonNode id = body.path("id");

            if (!id.isIntegralNumber()
                    || !id.canConvertToLong()
                    || id.longValue() <= 0) {
                throw new IllegalStateException(
                        "카카오 회원번호를 확인하지 못했습니다.");
            }

            String nickname = body.path("kakao_account")
                    .path("profile")
                    .path("nickname")
                    .asText("")
                    .strip();

            if (nickname.isBlank()) {
                throw new IllegalStateException(
                        "카카오 닉네임을 받지 못했습니다. "
                        + "닉네임 동의 설정을 확인하고 다시 로그인해주세요.");
            }

            return new KakaoUserInfoVO(id.longValue(), nickname);

        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "카카오 사용자 조회에 실패했습니다. HTTP "
                    + e.getRawStatusCode());

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "카카오 서버와 통신하지 못했습니다. 다시 시도해주세요.");
        }
    }
    
}
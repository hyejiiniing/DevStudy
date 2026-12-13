package com.devstudy.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devstudy.form.SignupForm;
import com.devstudy.mapper.MemberMapper;
import com.devstudy.service.MemberService;
import com.devstudy.vo.BoardVO;
import com.devstudy.vo.MemberVO;


@Service
public class MemberServiceImpl implements MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;

    public MemberServiceImpl(MemberMapper memberMapper,
                             PasswordEncoder passwordEncoder) {
        this.memberMapper = memberMapper;
        this.passwordEncoder = passwordEncoder;
        this.dummyPasswordHash =
                passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional(readOnly = true)
    public PostPage getMyPosts(Long memberIdx, int page) {
        BoardVO condition = new BoardVO();
        condition.setMemberIdx(memberIdx);
        long total = memberMapper.countMyPosts(condition);
        int pages = (int) Math.max(1L, Math.ceilDiv(total, condition.getPageSize()));
        int current = Math.max(1, Math.min(page, pages));
        condition.setPage(current);
        return new PostPage(memberMapper.selectMyPosts(condition), total, current, pages);
    }

    @Override
    public int memberCnt(MemberVO vo) throws Exception {
        return memberMapper.memberCnt(vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int signup(SignupForm form) throws Exception {

        if (form == null) {
            throw new IllegalArgumentException(
                    "회원가입 정보를 입력해주세요.");
        }

        String email = form.getEmail() == null
                ? ""
                : form.getEmail().strip().toLowerCase(Locale.ROOT);

        String nickname = form.getNickname() == null
                ? ""
                : form.getNickname().strip();

        String password = form.getPassword();

        if (email.length() > 254
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "올바른 이메일을 입력해주세요.");
        }

        if (nickname.length() < 2 || nickname.length() > 30) {
            throw new IllegalArgumentException(
                    "닉네임은 2~30자로 입력해주세요.");
        }

        if (password == null || password.length() < 10) {
            throw new IllegalArgumentException(
                    "비밀번호는 10자 이상 입력해주세요.");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "비밀번호는 UTF-8 기준 72바이트 이내로 입력해주세요.");
        }

        if (!password.equals(form.getPasswordConfirm())) {
            throw new IllegalArgumentException(
                    "비밀번호 확인이 일치하지 않습니다.");
        }

        MemberVO vo = new MemberVO();
        vo.setEmail(email);
        vo.setNickname(nickname);
        vo.setPassword(passwordEncoder.encode(password));

        try {
            return memberMapper.insertMember(vo);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException(
                    "이미 사용 중인 이메일 또는 닉네임입니다.", e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public MemberVO signin(MemberVO vo) throws Exception {

        if (vo == null || vo.getEmail() == null
                || vo.getPassword() == null) {
            return null;
        }

        String email = vo.getEmail().strip().toLowerCase(Locale.ROOT);
        String rawPassword = vo.getPassword();

        if (email.isEmpty() || email.length() > 254
                || rawPassword.isEmpty()
                || rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            return null;
        }

        MemberVO condition = new MemberVO();
        condition.setEmail(email);

        MemberVO member = memberMapper.selectMemberByEmail(condition);

        if (member == null) {
   
            passwordEncoder.matches(rawPassword, dummyPasswordHash);
            return null;
        }

        boolean passwordMatches =
                passwordEncoder.matches(rawPassword, member.getPassword());

        member.setPassword(null);

        if (!passwordMatches || !"ACTIVE".equals(member.getStatus())) {
            return null;
        }

        return member;
    }
    
    
    @Override
    @Transactional(
            rollbackFor = Exception.class,
            isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MemberVO signinKakao(
            Long kakaoId,
            String nickname) throws Exception {

        if (kakaoId == null || kakaoId <= 0) {
            throw new IllegalArgumentException(
                    "올바르지 않은 카카오 회원번호입니다.");
        }

        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException(
                    "카카오 닉네임이 없습니다.");
        }

        String baseNickname = nickname.strip();

        MemberVO condition = new MemberVO();
        condition.setKakaoId(kakaoId);

        for (int attempt = 0; attempt < 3; attempt++) {
            MemberVO member =
                    memberMapper.selectMemberByKakaoId(condition);

            if (member != null
                    && !"ACTIVE".equals(member.getStatus())) {
                throw new IllegalArgumentException(
                        "이용할 수 없는 계정입니다.");
            }

            // 첫 시도는 카카오 닉네임 그대로 사용
            // 중복이면 랜덤 문자를 붙임
            String suffix = attempt == 0
                    ? ""
                    : "_" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 8);

            String savedNickname =
                    limitNickname(baseNickname, 30 - suffix.length())
                    + suffix;

            try {
                if (member == null) {
                    MemberVO newMember = new MemberVO();
                    newMember.setKakaoId(kakaoId);
                    newMember.setNickname(savedNickname);

                    if (memberMapper.insertKakaoMember(newMember) != 1) {
                        throw new IllegalStateException(
                                "카카오 회원 등록에 실패했습니다.");
                    }

                } else {
                    return member;
                }

                MemberVO result =
                        memberMapper.selectMemberByKakaoId(condition);

                if (result == null
                        || !"ACTIVE".equals(result.getStatus())) {
                    throw new IllegalArgumentException(
                            "이용할 수 없는 계정입니다.");
                }

                result.setPassword(null);
                return result;

            } catch (DuplicateKeyException e) {
                if (attempt == 2) {
                    throw new IllegalStateException(
                            "닉네임 저장에 실패했습니다. 다시 시도해주세요.",
                            e);
                }
            }
        }

        throw new IllegalStateException(
                "카카오 로그인 처리에 실패했습니다.");
    }

    // 이모지도 고려해서 최대 글자 수 제한
    private String limitNickname(String value, int maxLength) {
        int length = value.codePointCount(0, value.length());

        if (length <= maxLength) {
            return value;
        }

        int endIndex = value.offsetByCodePoints(0, maxLength);
        return value.substring(0, endIndex);
    }
    
    @Override
    @Transactional(
            rollbackFor = Exception.class,
            isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MemberVO signinNaver(
            String naverId,
            String name,
            String email) throws Exception {

        if (naverId == null
                || naverId.isBlank()
                || naverId.length() > 64) {
            throw new IllegalArgumentException(
                    "올바르지 않은 네이버 회원 식별자입니다.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "네이버에서 이름을 받지 못했습니다.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "네이버에서 이메일을 받지 못했습니다.");
        }

        String baseNickname = name.strip();
        String normalizedEmail =
                email.strip().toLowerCase(java.util.Locale.ROOT);

        if (normalizedEmail.length() > 254
                || !normalizedEmail.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "올바르지 않은 이메일입니다.");
        }

        MemberVO condition = new MemberVO();
        condition.setNaverId(naverId);

        for (int attempt = 0; attempt < 4; attempt++) {

            MemberVO member =
                    memberMapper.selectMemberByNaverId(condition);

            if (member != null
                    && !"ACTIVE".equals(member.getStatus())) {
                throw new IllegalArgumentException(
                        "이용할 수 없는 계정입니다.");
            }

            // 같은 이메일을 다른 회원이 사용 중인지 확인
            MemberVO emailCondition = new MemberVO();
            emailCondition.setEmail(normalizedEmail);

            MemberVO emailOwner =
                    memberMapper.selectMemberByEmail(emailCondition);

            if (emailOwner != null
                    && (member == null
                        || !java.util.Objects.equals(
                                emailOwner.getMemberIdx(),
                                member.getMemberIdx()))) {
                throw new IllegalArgumentException(
                        "이미 다른 계정에서 사용하는 이메일입니다. "
                        + "기존 가입 방식으로 로그인해주세요.");
            }

            // 이름이 닉네임으로 사용 중이면 랜덤 문자 추가
            String suffix = attempt == 0
                    ? ""
                    : "_" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 8);

            int maxLength = 30 - suffix.length();

            int length = baseNickname.codePointCount(
                    0, baseNickname.length());

            String shortenedName = length <= maxLength
                    ? baseNickname
                    : baseNickname.substring(
                            0,
                            baseNickname.offsetByCodePoints(0, maxLength));

            String savedNickname = shortenedName + suffix;

            try {
                if (member == null) {
                    MemberVO newMember = new MemberVO();
                    newMember.setNaverId(naverId);
                    newMember.setNickname(savedNickname);
                    newMember.setEmail(normalizedEmail);

                    if (memberMapper.insertNaverMember(newMember) != 1) {
                        throw new IllegalStateException(
                                "네이버 회원 등록에 실패했습니다.");
                    }

                } else {
                    if (!normalizedEmail.equals(member.getEmail())) {
                        member.setEmail(normalizedEmail);

                        if (memberMapper.updateNaverMemberProfile(member) != 1) {
                            throw new IllegalStateException(
                                    "네이버 회원정보 변경에 실패했습니다.");
                        }
                    }
                }

            } catch (DuplicateKeyException e) {
                // 동시 요청으로 이메일이 먼저 등록된 경우도 확인
                MemberVO current =
                        memberMapper.selectMemberByNaverId(condition);

                MemberVO owner =
                        memberMapper.selectMemberByEmail(emailCondition);

                if (owner != null
                        && (current == null
                            || !java.util.Objects.equals(
                                    owner.getMemberIdx(),
                                    current.getMemberIdx()))) {
                    throw new IllegalArgumentException(
                            "이미 다른 계정에서 사용하는 이메일입니다. "
                            + "기존 가입 방식으로 로그인해주세요.",
                            e);
                }

                if (attempt == 3) {
                    throw new IllegalStateException(
                            "회원정보 저장에 실패했습니다. 다시 시도해주세요.",
                            e);
                }

                continue;
            }

            MemberVO saved =
                    memberMapper.selectMemberByNaverId(condition);

            if (saved == null) {
                throw new IllegalStateException(
                        "회원 정보를 확인하지 못했습니다.");
            }

            if (!"ACTIVE".equals(saved.getStatus())) {
                throw new IllegalArgumentException(
                        "이용할 수 없는 계정입니다.");
            }

            saved.setPassword(null);
            return saved;
        }

        throw new IllegalStateException(
                "네이버 로그인 처리에 실패했습니다.");
    }


    @Override
    @Transactional(readOnly = true)
    public MemberVO getMyProfile(Long memberIdx) {
        MemberVO condition = new MemberVO();
        condition.setMemberIdx(memberIdx);
        return memberMapper.selectMyProfile(condition);
    }

    @Override
    @Transactional
    public void changeNickname(Long memberIdx, String nickname) {
        String value = nickname == null ? "" : nickname.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 2 || length > 30 || value.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("닉네임은 줄바꿈 없이 2~30자로 입력해주세요.");
        }

        MemberVO change = new MemberVO();
        change.setMemberIdx(memberIdx);
        change.setNickname(value);
        try {
            if (memberMapper.updateMyNickname(change) != 1) {
                throw new IllegalArgumentException("회원 정보를 확인하고 다시 시도해주세요.");
            }
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임이에요.", e);
        }
    }
}

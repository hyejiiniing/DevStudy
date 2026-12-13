-- dev_study 데이터베이스에 한 번 적용
-- 기존 모집 글의 정원은 작성자가 수정 화면에서 설정할 수 있습니다.
ALTER TABLE board
    ADD COLUMN studyCapacity SMALLINT UNSIGNED NULL;

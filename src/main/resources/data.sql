INSERT INTO member(name,email,password) VALUES ('감자','potato@naver.com','$2a$12$WFPOxnJf3jnct3dMPS8SuOxryPTSn7t052RER7BzD4U86eilkSS9G');
INSERT INTO member(name,email,password) VALUES ('고구마','guma@naver.com','$2a$12$WFPOxnJf3jnct3dMPS8SuOxryPTSn7t052RER7BzD4U86eilkSS9G');


INSERT INTO play_list_article(version,view_cnt,like_cnt,address, latitude, longitude, created, updated,member_id) VALUES
(0,0,1,'서울 영등포구 여의도동 85', 37.5280, 126.9312, '2024-03-12 10:24:18', '2025-08-21 16:42:09',1),
(0,0,0,'서울 서초구 반포동 115-5', 37.5079, 126.9949, '2024-07-03 14:11:55', '2024-12-19 09:33:41',1),
(0,0,0,'서울 광진구 자양동 112', 37.5303, 127.0665, '2025-01-18 18:02:07', '2025-11-04 21:15:36',1),
(0,0,0,'서울 용산구 이촌동 302-215', 37.5210, 126.9796, '2024-02-27 08:44:52', '2024-06-10 13:09:28',1),
(0,0,0,'서울 마포구 망원동 205-4', 37.5487, 126.9041, '2025-04-06 12:36:14', '2025-09-30 19:27:03',1),
(0,0,0,'서울 마포구 상암동 482-182', 37.5690, 126.8850, '2024-11-09 20:18:45', '2025-02-16 11:54:22',1),
(0,0,0,'서울 강동구 천호동 351-1', 37.5401, 127.1148, '2025-05-21 07:59:01', '2025-12-02 22:41:10',2),
(0,0,0,'서울 서초구 잠원동 121', 37.5050, 127.0161, '2024-01-15 16:05:33', '2024-10-08 18:26:57',2),
(0,0,0,'서울 송파구 잠실동 1-1', 37.5112, 127.0987, '2025-02-02 09:47:26', '2025-06-14 14:52:48',2),
(0,0,0,'서울 영등포구 당산동 95-1', 37.5494, 126.8931, '2024-09-28 22:13:19', '2025-03-07 10:38:04',2),
(0,0,0,'서울 강서구 방화동 2-32', 37.5684, 126.8152, '2024-05-19 11:01:42', '2024-11-26 17:49:58',2),
(0,0,0,'서울 영등포구 양화동 95', 37.5347, 126.8967, '2025-03-11 15:28:09', '2025-10-19 20:06:31',2);

INSERT INTO hashtag(tag_name) VALUES('겨울');
INSERT INTO hashtag(tag_name) VALUES('행복');

INSERT INTO song(text,href)
VALUES
    ('Pentatonix','https://youtube.com/watch?v=pFjdfjrtf1Q');
INSERT INTO song (text,href)
VALUES
    ('[Playlist] 슬슬 연말 분위기를 내볼까요? | 퍼펙트 크리스마스 캐롤 플레이리스트🎄🎅🎁', 'https://youtube.com/watch?v=a_80o2lDYec');

INSERT INTO song_playlist_map(song_id, play_list_article_id)
    SELECT  s.id, p.id
    FROM song s
    CROSS JOIN play_list_article p
    WHERE p.address = '서울 영등포구 여의도동 85'
    AND s.href IN (
    'https://youtube.com/watch?v=pFjdfjrtf1Q',
    'https://youtube.com/watch?v=a_80o2lDYec'
    );

INSERT INTO tag_playlist_map(hashtag_id,play_list_article_id)
    SELECT  h.id, p.id
    FROM hashtag h
    CROSS JOIN play_list_article p
    WHERE p.address = '서울 영등포구 여의도동 85'
    AND h.tag_name IN('행복','겨울');


    INSERT INTO tag_playlist_map(hashtag_id,play_list_article_id)
    SELECT  h.id, p.id
    FROM hashtag h
    CROSS JOIN play_list_article p
    WHERE p.address = '서울 서초구 반포동 115-5'
    AND h.tag_name IN('행복','겨울');


INSERT INTO post_like(play_list_article_id,member_id)  VALUES (1,1);
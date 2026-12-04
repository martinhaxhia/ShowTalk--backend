DO $$
DECLARE
moderator_id BIGINT;
    viewer_one_id BIGINT;
    viewer_two_id BIGINT;
    live_program_id BIGINT;
    first_comment_id BIGINT;
    second_comment_id BIGINT;

    demo_password TEXT :=
        '$2a$10$iSbgjnNuWh/VLepBZX8kT.5SvalMqD7Jt9gFA/maC4NukEhdK38Q.';
BEGIN
    -- Users
INSERT INTO app_user (username, email, password_hash, role)
VALUES (
           'demo_moderator',
           'moderator@example.com',
           demo_password,
           'MODERATOR'
       )
    RETURNING id INTO moderator_id;

INSERT INTO app_user (username, email, password_hash, role)
VALUES (
           'demo_alice',
           'alice@example.com',
           demo_password,
           'USER'
       )
    RETURNING id INTO viewer_one_id;

INSERT INTO app_user (username, email, password_hash, role)
VALUES (
           'demo_bob',
           'bob@example.com',
           demo_password,
           'USER'
       )
    RETURNING id INTO viewer_two_id;

-- Live when the migration runs
INSERT INTO program (
    title, category, description,
    start_time, end_time, created_by
)
VALUES (
           'Demo Live Debate',
           'DEBATE',
           'A discussion about technology and everyday life.',
           CURRENT_TIMESTAMP - INTERVAL '1 hour',
           CURRENT_TIMESTAMP + INTERVAL '3 hours',
           moderator_id
       )
    RETURNING id INTO live_program_id;

-- Upcoming when the migration runs
INSERT INTO program (
    title, category, description,
    start_time, end_time, created_by
)
VALUES (
           'Demo Reality Night',
           'REALITY',
           'Discuss the next episode together.',
           CURRENT_TIMESTAMP + INTERVAL '1 day',
           CURRENT_TIMESTAMP + INTERVAL '1 day 2 hours',
           moderator_id
       );

-- Already finished
INSERT INTO program (
    title, category, description,
    start_time, end_time, created_by
)
VALUES (
           'Demo Previous Debate',
           'DEBATE',
           'An earlier discussion available for browsing.',
           CURRENT_TIMESTAMP - INTERVAL '2 days',
           CURRENT_TIMESTAMP - INTERVAL '1 day',
           moderator_id
       );

-- Comments
INSERT INTO comment (program_id, user_id, text)
VALUES (
           live_program_id,
           viewer_one_id,
           'Interesting discussion!'
       )
    RETURNING id INTO first_comment_id;

INSERT INTO comment (program_id, user_id, text)
VALUES (
           live_program_id,
           viewer_two_id,
           'I would like to hear more about this topic.'
       )
    RETURNING id INTO second_comment_id;

-- Each viewer likes the other viewer's comment
INSERT INTO comment_like (comment_id, user_id)
VALUES
    (first_comment_id, viewer_two_id),
    (second_comment_id, viewer_one_id);
END $$;

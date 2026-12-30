SELECT COUNT(*) FROM authority
WHERE authority = :authority
  AND user_id IN (SELECT id FROM `user` WHERE username = :username)

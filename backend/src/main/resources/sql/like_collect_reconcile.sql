-- 一键校准点赞/收藏计数（MySQL 8+）
-- 建议在业务低峰执行，并先备份数据库

START TRANSACTION;

-- 1) 去重（保留最小 id）
DELETE t1 FROM post_like t1
JOIN post_like t2
  ON t1.user_id = t2.user_id AND t1.post_id = t2.post_id AND t1.id > t2.id;

DELETE t1 FROM post_collect t1
JOIN post_collect t2
  ON t1.user_id = t2.user_id AND t1.post_id = t2.post_id AND t1.id > t2.id;

DELETE t1 FROM goods_collect t1
JOIN goods_collect t2
  ON t1.user_id = t2.user_id AND t1.goods_id = t2.goods_id AND t1.id > t2.id;

DELETE t1 FROM goods_like t1
JOIN goods_like t2
  ON t1.user_id = t2.user_id AND t1.goods_id = t2.goods_id AND t1.id > t2.id;

DELETE t1 FROM material_like t1
JOIN material_like t2
  ON t1.user_id = t2.user_id AND t1.material_id = t2.material_id AND t1.id > t2.id;

DELETE t1 FROM material_collect t1
JOIN material_collect t2
  ON t1.user_id = t2.user_id AND t1.material_id = t2.material_id AND t1.id > t2.id;

-- 2) 清理悬空关系
DELETE pl FROM post_like pl LEFT JOIN post p ON p.id = pl.post_id WHERE p.id IS NULL;
DELETE pc FROM post_collect pc LEFT JOIN post p ON p.id = pc.post_id WHERE p.id IS NULL;
DELETE gc FROM goods_collect gc LEFT JOIN goods g ON g.id = gc.goods_id WHERE g.id IS NULL;
DELETE gl FROM goods_like gl LEFT JOIN goods g ON g.id = gl.goods_id WHERE g.id IS NULL;
DELETE ml FROM material_like ml LEFT JOIN material m ON m.id = ml.material_id WHERE m.id IS NULL;
DELETE mc FROM material_collect mc LEFT JOIN material m ON m.id = mc.material_id WHERE m.id IS NULL;

-- 3) 主表计数回填（以关系表真实数据为准）
UPDATE post p
LEFT JOIN (
  SELECT post_id, COUNT(DISTINCT user_id) AS c
  FROM post_like GROUP BY post_id
) x ON x.post_id = p.id
SET p.like_count = COALESCE(x.c, 0);

UPDATE post p
LEFT JOIN (
  SELECT post_id, COUNT(DISTINCT user_id) AS c
  FROM post_collect GROUP BY post_id
) x ON x.post_id = p.id
SET p.collect_count = COALESCE(x.c, 0);

UPDATE goods g
LEFT JOIN (
  SELECT goods_id, COUNT(DISTINCT user_id) AS c
  FROM goods_like GROUP BY goods_id
) x ON x.goods_id = g.id
SET g.like_count = COALESCE(x.c, 0);

UPDATE goods g
LEFT JOIN (
  SELECT goods_id, COUNT(DISTINCT user_id) AS c
  FROM goods_collect GROUP BY goods_id
) x ON x.goods_id = g.id
SET g.collect_count = COALESCE(x.c, 0);

UPDATE material m
LEFT JOIN (
  SELECT material_id, COUNT(DISTINCT user_id) AS c
  FROM material_like GROUP BY material_id
) x ON x.material_id = m.id
SET m.like_count = COALESCE(x.c, 0);

UPDATE material m
LEFT JOIN (
  SELECT material_id, COUNT(DISTINCT user_id) AS c
  FROM material_collect GROUP BY material_id
) x ON x.material_id = m.id
SET m.collect_count = COALESCE(x.c, 0);

COMMIT;

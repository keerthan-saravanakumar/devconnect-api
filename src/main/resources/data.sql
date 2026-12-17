-- Reference skills so developers and projects can be linked to skill ids.
-- Re-runs on every startup; the NOT EXISTS guard keeps it from inserting duplicates.
INSERT INTO skills (name, category)
SELECT v.name, v.category
FROM (VALUES
    (1, 'Java', 'Language'),
    (2, 'Python', 'Language'),
    (3, 'SQL', 'Database'),
    (4, 'Spring Boot', 'Framework'),
    (5, 'React', 'Frontend'),
    (6, 'Docker', 'DevOps'),
    (7, 'Git', 'Tools'),
    (8, 'Machine Learning', 'Data & ML')
) AS v(ord, name, category)
WHERE NOT EXISTS (SELECT 1 FROM skills s WHERE s.name = v.name)
ORDER BY v.ord;

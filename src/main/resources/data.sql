-- =============================================================================
-- Spring Modulith Dog Adoption Service - Sample Data
-- =============================================================================

-- Insert Prancer - the infamous demonic chihuahua from the viral adoption post
-- https://www.usatoday.com/story/news/nation/2021/01/30/prancer-demonic-chihuahua-adoption-post-goes-viral/4320940001/
INSERT INTO dogs (id, name, owner, description) VALUES
(45, 'Prancer', NULL, 'A demonic, neurotic, man-hating, animal-hating, children-hating dog that looks like a gremlin. He''s only two years old and has the personality of a 13-year-old Victorian child bride. He bonded with a woman who is his whole world and he loves her unconditionally. Men make him feel very insecure, and he will NOT tolerate them. If you have a boyfriend, dump him or rehome the boyfriend. He''s 100% rage in a tiny body.')
ON CONFLICT (id) DO NOTHING;

-- Insert Peanut - a much nicer dog for comparison
INSERT INTO dogs (id, name, owner, description) VALUES
(46, 'Peanut', NULL, 'A sweet, lovable golden retriever mix who gets along with everyone - kids, cats, other dogs, and even the mail carrier. She knows basic commands and loves belly rubs more than anything. The perfect family companion.')
ON CONFLICT (id) DO NOTHING;

-- Insert a few more dogs for testing
INSERT INTO dogs (id, name, owner, description) VALUES
(47, 'Luna', NULL, 'A playful husky who loves to run and needs an active family. Great with children and has beautiful blue eyes.'),
(48, 'Max', NULL, 'A calm senior beagle looking for a quiet forever home. House trained and good with cats.'),
(49, 'Bella', NULL, 'An energetic border collie who would thrive on a farm or with an owner who can keep up with her intelligence.')
ON CONFLICT (id) DO NOTHING;

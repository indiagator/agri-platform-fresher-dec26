-- A list of short texts, as contracts.md section 1 asks for kinds, skills and languages: VARCHAR(40)[] in the table, a List in Java.
ALTER TABLE example_notes ADD COLUMN tags VARCHAR(40)[] NOT NULL DEFAULT '{}';

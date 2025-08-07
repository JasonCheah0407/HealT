BEGIN TRANSACTION;
CREATE TABLE IF NOT EXISTS "ingredients" (
	"id"	INTEGER,
	"name"	TEXT NOT NULL,
	"quantity"	REAL NOT NULL,
	"unit"	TEXT NOT NULL,
	"expiry_date"	TEXT NOT NULL,
	PRIMARY KEY("id" AUTOINCREMENT)
);
INSERT INTO "ingredients" VALUES (1,'Peanuts',41.0,'packets','2024-05-23');
INSERT INTO "ingredients" VALUES (2,'Sugar',5.23,'kg','-');
INSERT INTO "ingredients" VALUES (3,'Snickers',90.0,'pc','-');
INSERT INTO "ingredients" VALUES (4,'RIce',20.0,'kg','-');
COMMIT;

/*
users Table
*/
INSERT INTO users(id,username,email,password_hash) VALUES(1,'snehil','snehil@vulnpay.com','$2a$12$QWM5G1SF9X3aK/wVZS5xTuTiilkOgR3/1V73SW0EBQOVXb9Z0jcla');
INSERT INTO users(id,username,email,password_hash) VALUES(2,'alice','alice@vulnpay.com','$2a$12$N0rqzwo7hKPF/lTNQFa/6exfr/suYx0VP/duQkK3nqaHPjjrsqhVC');
INSERT INTO users(id,username,email,password_hash) VALUES(3,'bob','bob@vulnpay.com','$2a$12$Yh2/ASNfRdDHfb9ZsqOyOu9JFe2DQFEIvIFyJHYg3wD65hmTYzYgC');
INSERT INTO users(id,username,email,password_hash) VALUES(4,'kevin','kevin@vulnpay.com','$2a$12$8Acxs5OKJklQT6o5H1fTrO4.hSYAksdv0h7VcGEs2YTiCibHgzCHm');

/*
accounts Table
*/

INSERT INTO accounts(id,user_id,upi_id,account_number,balance) VALUES(1,1,'snehil@vulnpay','50100482910412',75050.00);
INSERT INTO accounts(id,user_id,upi_id,account_number,balance) VALUES(2,2,'alice@vulnpay','50100482910413',2090.10);
INSERT INTO accounts(id,user_id,upi_id,account_number,balance) VALUES(3,3,'bob@vulnpay','50100482910414',1850.20);
INSERT INTO accounts(id,user_id,upi_id,account_number,balance) VALUES(4,4,'kevin@vulnpay','50100482910415',12400.00);


/*
transactions Table
*/
INSERT INTO transactions(id,sender_account_id,receiver_account_id,amount,note,timestamp) VALUES (1,2,3,250.00,'Dinner Split','2026-11-20T10:15:30Z');
INSERT INTO transactions(id,sender_account_id,receiver_account_id,amount,note,timestamp) VALUES (2,3,1,499.00,'Private invoice #88','2026-11-21T14:30:00Z');
INSERT INTO transactions(id,sender_account_id,receiver_account_id,amount,note,timestamp) VALUES (3,4,1,1500.00,'Electronics order #104','2026-11-22T09:05:00Z');


ALTER TABLE transactions ALTER COLUMN id RESTART WITH 4;

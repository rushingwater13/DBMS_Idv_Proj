--Case 1 Stored Procedure---------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS IP_option_1
GO
DROP TYPE IF EXISTS visit_prog_info 
GO
CREATE TYPE visit_prog_info AS TABLE (
    NPname VARCHAR(30),
    progname VARCHAR(30),
    visitdate DATE,
    accessibilityneeds VARCHAR(50)
);
GO
CREATE PROCEDURE IP_option_1
@ID_number INT,
@first_name VARCHAR(20),
@last_name VARCHAR(20),
@middle_initial VARCHAR(1),
@date_of_birth DATE,
@gender VARCHAR(20),
@street VARCHAR(20),
@city VARCHAR(20),
@state_ VARCHAR(2),
@postal_code VARCHAR(10),
@subscribed_to_newsletter CHAR(1),
@phone_string VARCHAR(100),
@email_string VARCHAR(100),
@program_info visit_prog_info READONLY
AS
BEGIN
INSERT INTO Person(ID_number, first_name, last_name, middle_initial, date_of_birth, gender, street, city, state_, postal_code, subscribed_to_newsletter) VALUES (@ID_number, @first_name, @last_name, @middle_initial, @date_of_birth, @gender, @street, @city, @state_, @postal_code, @subscribed_to_newsletter);

INSERT INTO Visitor(ID_number) VALUES (@ID_number);

;WITH phone_list AS (
    SELECT TRIM(value) AS phone_num
    FROM string_split(@phone_string, ',')
    WHERE value <> ''
)
INSERT INTO Phone_number(ID_number, phone_num)
SELECT @ID_number, phone_num FROM phone_list;

;WITH email_list AS (
    SELECT TRIM(value) AS email_addr
    FROM string_split(@email_string, ',')
    WHERE value <> ''
)
INSERT INTO Email_address(ID_number, email_addr)
SELECT @ID_number, email_addr FROM email_list;

INSERT INTO Enrolls(Visitor_ID, NP_name, prog_name, visit_date, accessibility_needs)
SELECT @ID_number, NPname, progname, visitdate, accessibilityneeds
FROM @program_info
END;
GO

--Case 4 Stored Procedure---------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS IP_option_4
GO
CREATE PROCEDURE IP_option_4
@ID_number INT,
@anon CHAR(1),
@donation_date DATE,
@donation_amount INT,
@camp_name VARCHAR(30),
@check_num VARCHAR(10),
@card_type VARCHAR(10),
@last_four CHAR(4),
@exp_date DATE,
@donation_type VARCHAR(5)
AS
BEGIN

IF NOT EXISTS (SELECT 1 FROM Donor WHERE ID_number = @ID_number)
    INSERT INTO Donor (ID_number, pref_for_anon) VALUES (@ID_number, @anon);

IF @donation_type = 'card'
    INSERT INTO Credit_Card_Donation(Donor_ID, donation_date, amount, campaign_name, card_type, last_four_digits, exp_date) VALUES (@ID_number, @donation_date, @donation_amount, @camp_name, @card_type, @last_four, @exp_date);
ELSE
    INSERT INTO Check_Donation(Donor_ID, donation_date, amount, campaign_name, check_number) VALUES (@ID_number, @donation_date, @donation_amount, @camp_name, @check_num);
END;
GO

--Case 7 Stored Procedure---------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS IP_option_7
GO
CREATE PROCEDURE IP_option_7
@park_name VARCHAR(30),
@prog_name VARCHAR(30),
@prog_type VARCHAR(30),
@start_date DATE,
@prog_duration INT
AS
BEGIN
INSERT INTO Program(NP_name, prog_name, prog_type, start_date_, duration) VALUES (@park_name, @prog_name, @prog_type, @start_date, @prog_duration);
END;
GO
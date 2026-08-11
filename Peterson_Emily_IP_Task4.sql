--IP----------------------------------------------------------
CREATE TABLE Person (
    ID_number int NOT NULL,
    first_name VARCHAR(20) NOT NULL,
    last_name VARCHAR(20) NOT NULL,
    middle_initial VARCHAR(1),
    date_of_birth DATE NOT NULL,
    age AS (
        DATEDIFF(YEAR, date_of_birth, GETDATE())
        - Case
            WHEN DATEADD(YEAR, DATEDIFF(YEAR, date_of_birth, GETDATE()), date_of_birth) > GETDATE()
            THEN 1 ELSE 0
        END
    ),
    gender VARCHAR(20) NOT NULL,
        CHECK (gender IN ('male', 'female', 'other')), --these are the normal options for a government form, right?
    street VARCHAR(20) NOT NULL,
    city VARCHAR(20) NOT NULL,
    state_ VARCHAR(2) NOT NULL,
    postal_code VARCHAR(10) NOT NULL,
    subscribed_to_newsletter CHAR(1) NOT NULL,
        CHECK (subscribed_to_newsletter IN ('y', 'n')),
    PRIMARY KEY (ID_number),
);

CREATE TABLE Phone_number (
    ID_number int NOT NULL,
    phone_num VARCHAR(15) NOT NULL,
    PRIMARY KEY (ID_number, phone_num),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE TABLE Email_address (
    ID_number int NOT NULL,
    email_addr VARCHAR(40) NOT NULL,
    PRIMARY KEY (ID_number, email_addr),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE TABLE Emergency_Contact (
    ID_number int NOT NULL,
    name_ VARCHAR(30) NOT NULL,
    relationship VARCHAR(20) NOT NULL,
    phone_num VARCHAR(15) NOT NULL,
    PRIMARY KEY (ID_number, name_),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE TABLE Ranger (
    ID_number int NOT NULL,
    start_date_ DATE NOT NULL,
    yrs_of_service AS (
        DATEDIFF(YEAR, start_date_, GETDATE())
        - Case
            WHEN DATEADD(YEAR, DATEDIFF(YEAR, start_date_, GETDATE()), start_date_) > GETDATE()
            THEN 1 ELSE 0
        END
    )
    PRIMARY KEY (ID_number),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE TABLE Certification (
    Ranger_ID int NOT NULL,
    certif VARCHAR(40) NOT NULL,
    PRIMARY KEY (Ranger_ID, certif),
    FOREIGN KEY (Ranger_ID) REFERENCES Ranger(ID_number),
);

CREATE TABLE Researcher (
    ID_number int NOT NULL,
    research_field VARCHAR(40) NOT NULL,
    hire_date DATE NOT NULL,
    salary int NOT NULL,
    PRIMARY KEY (ID_number),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE TABLE Ranger_Team (
    Team_ID int NOT NULL,
    focus_area VARCHAR(30) NOT NULL,
    formation_date DATE NOT NULL,
    Researcher_ID int,
    PRIMARY KEY (Team_ID),
    FOREIGN KEY (Researcher_ID) REFERENCES Researcher(ID_number),
);

CREATE TABLE Works (
    Ranger_ID int NOT NULL,
    Team_ID int NOT NULL,
    status_ VARCHAR(8) NOT NULL,
        CHECK (status_ IN ('active', 'inactive')),
    role_ VARCHAR(10) NOT NULL,
        CHECK (role_ IN ('leader', 'member')),
    PRIMARY KEY (Ranger_ID),
    FOREIGN KEY (Ranger_ID) REFERENCES Ranger(ID_number),
    FOREIGN KEY (Team_ID) REFERENCES Ranger_Team(Team_ID),
);

CREATE INDEX idx_Works_Team
ON Works (Team_ID);

CREATE TABLE Mentoring (
    mentor_ID int NOT NULL,
    mentoree_ID int NOT NULL,
    start_date_ DATE NOT NULL,
    PRIMARY KEY (mentor_ID),
    FOREIGN KEY (mentor_ID) REFERENCES Ranger(ID_number),
    FOREIGN KEY (mentoree_ID) REFERENCES Ranger(ID_number),
);

CREATE INDEX idx_Team_Researcher
ON Ranger_Team (Researcher_ID);

CREATE TABLE Report (
    Team_ID int NOT NULL,
    report_date DATE NOT NULL,
    summary VARCHAR(200) NOT NULL,
    PRIMARY KEY (Team_ID, report_date),
);

CREATE TABLE National_Park (
    NP_name VARCHAR(30) NOT NULL,
    street VARCHAR(20) NOT NULL,
    city VARCHAR(20) NOT NULL,
    state_ VARCHAR(2) NOT NULL,
    postal_code VARCHAR(10) NOT NULL,
    date_established DATE NOT NULL,
    visitor_capacity int NOT NULL,
    PRIMARY KEY (NP_name),
);

CREATE TABLE Operates (
    Team_ID int NOT NULL,
    NP_name VARCHAR(30) NOT NULL,
    PRIMARY KEY (Team_ID, NP_name),
    FOREIGN KEY (Team_ID) REFERENCES Ranger_Team(Team_ID),
    FOREIGN KEY (NP_name) REFERENCES National_Park(NP_name),
);

CREATE TABLE Conservation_Projects (
    project_ID int NOT NULL,
    name_ VARCHAR(30) NOT NULL,
    start_date_ DATE NOT NULL,
    budget int NOT NULL,
    NP_name VARCHAR(30) NOT NULL,
    PRIMARY KEY (project_ID),
    FOREIGN KEY (NP_name) REFERENCES National_Park(NP_name),
);

CREATE TABLE Visitor (
    ID_number int NOT NULL,
    PRIMARY KEY (ID_number),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE TABLE Park_Pass (
    pass_ID int NOT NULL,
    pass_type VARCHAR(10) NOT NULL,
        CHECK (pass_type IN ('annual', 'day', 'weekend')),
    exp_date DATE NOT NULL,
    PRIMARY KEY (pass_ID),
);

CREATE INDEX idx_Pass_Exp
ON Park_Pass (exp_date);

CREATE TABLE Holds (
    Visitor_ID int NOT NULL,
    pass_ID int NOT NULL,
    PRIMARY KEY (Visitor_ID),
    FOREIGN KEY (pass_ID) REFERENCES Park_Pass(pass_ID),
);

CREATE INDEX idx_Holds_passID
ON Holds (pass_ID);

CREATE TABLE Program (
    NP_name VARCHAR(30) NOT NULL,
    prog_name VARCHAR(30) NOT NULL,
    prog_type VARCHAR(30) NOT NULL,
    start_date_ DATE NOT NULL,
    duration int NOT NULL,
    PRIMARY KEY (NP_name, prog_name),
    FOREIGN KEY (NP_name) REFERENCES National_Park(NP_name),
);

CREATE INDEX idx_Program_Date
ON Program (start_date_);

CREATE TABLE Enrolls (
    Visitor_ID int NOT NULL,
    NP_name VARCHAR(30) NOT NULL,
    prog_name VARCHAR(30) NOT NULL,
    visit_date DATE NOT NULL,
    accessibility_needs VARCHAR(50),
    PRIMARY KEY (Visitor_ID, NP_name, prog_name),
    FOREIGN KEY (Visitor_ID) REFERENCES Visitor(ID_number),
    FOREIGN KEY (NP_name) REFERENCES National_Park(NP_name),
);

CREATE TABLE Donor (
    ID_number int NOT NULL,
    pref_for_anon CHAR(1) NOT NULL,
        CHECK (pref_for_anon IN ('y', 'n')),
    PRIMARY KEY (ID_number),
    FOREIGN KEY (ID_number) REFERENCES Person(ID_number),
);

CREATE INDEX idx_Donor_Anon
ON Donor (pref_for_anon);

CREATE TABLE Check_Donation (
    Donor_ID int NOT NULL,
    donation_date DATE NOT NULL,
    amount int NOT NULL,
    campaign_name VARCHAR(30),
    check_number VARCHAR(10) NOT NULL,
    PRIMARY KEY (Donor_ID, donation_date),
    FOREIGN KEY (Donor_ID) REFERENCES Donor(ID_number),
);

CREATE TABLE Credit_Card_Donation (
    Donor_ID int NOT NULL,
    donation_date DATE NOT NULL,
    amount int NOT NULL,
    campaign_name VARCHAR(30),
    card_type VARCHAR(10) NOT NULL,
    last_four_digits CHAR(4) NOT NULL,
    exp_date DATE NOT NULL,
    PRIMARY KEY (Donor_ID, donation_date),
    FOREIGN KEY (Donor_ID) REFERENCES Donor(ID_number),
);





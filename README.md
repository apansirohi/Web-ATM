##### ATM System – Web Application (Java + Spark + HTML/JS)



A simple ATM System implemented as a Java-based web application using:

1)Java 11+

2)Spark Java Web Framework

3)Maven+(.m2)

4)HTML/CSS/JavaScript (Frontend)



This project demonstrates a complete software engineering workflow including authentication, withdrawal, balance inquiry, PIN change, mini statements, and session management.



###### Features - 

1)User Authentication

2)Login using Card Number + PIN

3)Session-based authentication



###### Banking Operations - 

1)Balance Inquiry

2)Cash Withdrawal

3)Fast Cash (₹1000)

4)PIN Change

5)Mini Statement (Last 5 transactions)



###### Bank Simulation - 

In-memory bank database

Saves PIN, balance, transactions dynamically



###### Frontend - 

1)Clean UI using HTML + CSS

2)Interactive operations via JavaScript (Fetch API)

3)Tech Stack



###### Backend - 

1)Java 11+

2)Spark Java Framework

3)Maven

4)Gson (JSON library)

###### 

###### Frontend - 

1)HTML5

2)CSS3

3)JavaScript (Fetch API)

###### 

###### Project Structure - ( On my Local Device)

###### 

atm-web/

├─ pom.xml

└─ src/

&nbsp;  └─ main/

&nbsp;     ├─ java/

&nbsp;     │  └─ com/example/atm/

&nbsp;     │     ├─ ATMWebApp.java

&nbsp;     │     ├─ BankServer.java

&nbsp;     │     ├─ Account.java

&nbsp;     │     ├─ Transaction.java

&nbsp;     │     └─ TransactionType.java

&nbsp;     └─ resources/

&nbsp;        └─ public/

&nbsp;           ├─ index.html

&nbsp;           ├─ script.js

&nbsp;           └─ style.css





###### Prerequisites - 

1)Java 11 or higher

2)Maven installed (mvn -v should work)



###### 

###### Steps - 

1)Clone the repo:

git clone https://github.com/apansirohi/atm-web.git

cd atm-web





###### Build the project:

mvn clean install





###### Run the application:

mvn exec:java





###### Open the ATM Web UI:

http://localhost:8080





###### Sample Login Details

Card Number	PIN	Balance

CARD1111	1234	₹15000

CARD2222	5678	₹8000







###### API Endpoints (Internal)

Method	Endpoint	Description

POST	/api/login	Authenticate user

GET	/api/balance	Get account balance

POST	/api/withdraw	Withdraw money

POST	/api/fastcash	Withdraw ₹1000

POST	/api/changepin	Change PIN

GET	/api/ministatement	Get last 5 transactions





###### Author



Apan Sirohi

B.Tech CSE, VIT Bhopal


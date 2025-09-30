step 1: firstly arrange in proper hirerachy as given
          -->  backend\src\currencyconverterserver.java
                           \gson-2.10.1.jar
        -->frontend\index.html
                    \style.css(optional)

step 2: then in terminal to get output u should ->
        first run .jar soo to that follow:
        -->   cd backend\src 
               -->   dir gson-2.10.1.jar

step 3: Now  run main folder:
        ---> javac -cp gson-2.10.1.jar CurrencyConverterServer.java
    Lastly:
        ---> java -cp ".;gson-2.10.1.jar" CurrencyConverterServer (server started)

step 4: Go to live Server 
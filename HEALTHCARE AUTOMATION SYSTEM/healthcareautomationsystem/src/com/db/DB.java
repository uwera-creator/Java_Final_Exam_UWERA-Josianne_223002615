package com.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DB {
 public static Connection getConnection() throws Exception{
	 Class.forName("com.mysql.cj.jdbc.Driver");
	 String url ="jdbc:mysql://localhost/healthcare_db";
	 String user ="root";
	 String password ="";
	 return DriverManager.getConnection(url, user, password);
 }
}

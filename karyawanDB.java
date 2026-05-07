/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package koneksi;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;


/**
 *
 * @author FLEX-5
 */
public class karyawanDB {
    String user = "root";
    String pass;
    private ResultSet rs = null;
    private Connection cn = null;
    private Statement st = null;
    
    public static String PathReport=System.getProperty("user.dir") + "/src/report/";
    private static Connection koneksi;
    public static Connection getKoneksi() throws Exception{
        if(koneksi==null){
            try {
                String url = new String();
                String user=new String();
                String password=new String();
                url="jdbc:mysql://localhost:3306/db_kry";
                user="root";
                password="";
                Class.forName("com.mysql.cj.jdbc.Driver");
                koneksi=DriverManager.getConnection(url, user, password);
            }catch (SQLException e){
                System.out.println("Error koneksi gagal!");
            }
        }
        return koneksi;
    }
}

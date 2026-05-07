package Koneksi;
/**
 *
 * @author tarie
 */
import java.sql.*;
public class koneksiDB {
    private Connection koneksi;
    public static String PathReport=System.getProperty("user.dir") +
"/src/report/";
    public Connection getKoneksi(){
        return koneksi;
    }

        public void koneksiDatabase(){
            try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try {
                String url = "jdbc:mysql://localhost:3306/db_kry";
                koneksi = DriverManager.getConnection(url, "root", "");
            }catch (SQLException se){
                System.out.println("Koneksi Gagal...."+se.getMessage());
                System.exit(0);
            }
            }catch (ClassNotFoundException cnfe){
                System.out.println("Driver tidak ditemukan !!!"+cnfe.getMessage());
                System.exit(0);
            }
        }
}
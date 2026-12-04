module pagina_inicial {
    requires javafx.controls;
    requires javafx.fxml;
    
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    opens infrastructure.pagina_inicial to javafx.fxml;
    exports infrastructure.pagina_inicial;
}

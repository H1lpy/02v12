module ru.demo.sessia12 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.desktop;
    requires java.naming;

    opens ru.demo.sessia12 to javafx.fxml;
    exports ru.demo.sessia12;
    opens ru.demo.sessia12.model to org.hibernate.orm.core, javafx.base;
}
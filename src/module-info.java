module ChaCuN {
    requires javafx.controls;
    requires java.net.http;
    requires java.desktop;
    requires jdk.xml.dom;

    exports ch.epfl.chacun;
    exports ch.epfl.chacun.gui;
    exports ch.epfl.chacun.gui.tests;
}
package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class HomeScreenController {
    
    @FXML
    void Regra(ActionEvent event){
        try {
            App.setRoot("regras");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

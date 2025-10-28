package com.example.calculators;

import com.example.calculators.dao.CalculationDAO;
import com.example.calculators.dao.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class HistoryWindow extends Stage {

    public HistoryWindow(User currentUser){
        if(currentUser==null) throw new IllegalArgumentException("User cannot be null");
        TableView<CalculationRecord> table = new TableView<>();
        table.setPrefWidth(600);

        TableColumn<CalculationRecord,String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<CalculationRecord,String> inputCol = new TableColumn<>("Входные данные");
        inputCol.setCellValueFactory(new PropertyValueFactory<>("input"));
        TableColumn<CalculationRecord,String> resultCol = new TableColumn<>("Результат");
        resultCol.setCellValueFactory(new PropertyValueFactory<>("result"));
        TableColumn<CalculationRecord,String> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        table.getColumns().addAll(typeCol,inputCol,resultCol,dateCol);

        List<String[]> calculations = "ADMIN".equalsIgnoreCase(currentUser.getRole())
                ? CalculationDAO.getAllCalculations()
                : CalculationDAO.getUserCalculations(currentUser.getId());

        ObservableList<CalculationRecord> data = FXCollections.observableArrayList();
        calculations.forEach(arr -> data.add(new CalculationRecord(arr[0],arr[1],arr[2],arr[3])));

        table.setItems(data);
        VBox vbox = new VBox(table);
        Scene scene = new Scene(vbox,600,600);
        this.setScene(scene); this.setTitle("История вычислений");
    }

    public static class CalculationRecord{
        private final String type,input,result,date;
        public CalculationRecord(String type,String input,String result,String date){
            this.type=type; this.input=input; this.result=result; this.date=date;
        }
        public String getType(){return type;}
        public String getInput(){return input;}
        public String getResult(){return result;}
        public String getDate(){return date;}
    }
}

package ru.demo.sessia12;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.demo.sessia12.model.Enterprise;
import ru.demo.sessia12.repository.EnterpriseDao;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class EnterpriseController implements Initializable {

    @FXML public TableColumn<Enterprise, String> numberpp;
    @FXML public TableColumn<Enterprise, Integer> code;
    @FXML public TableColumn<Enterprise, String> name;
    @FXML public TableColumn<Enterprise, Integer> energyAmount;
    @FXML public TableColumn<Enterprise, Integer> paymentMonth;
    @FXML public TableView<Enterprise> tableView;
    @FXML private TextField searchNameField;
    @FXML private ComboBox<String> monthFilterComboBox;
    @FXML private ComboBox<String> sortComboBox;

    private EnterpriseDao enterpriseDao = new EnterpriseDao();

    private final String[] months = {
            "Все месяцы", "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    };

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCellTable();
        initMonthComboBox();
        initSortComboBox();
        setupListeners();
        filterData();
    }

    private void setCellTable() {
        numberpp.setCellValueFactory(new PropertyValueFactory<>("id"));
        code.setCellValueFactory(new PropertyValueFactory<>("code"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        energyAmount.setCellValueFactory(new PropertyValueFactory<>("energyAmount"));
        paymentMonth.setCellValueFactory(new PropertyValueFactory<>("paymentMonth"));
    }

    private void initMonthComboBox() {
        monthFilterComboBox.getItems().addAll(months);
        monthFilterComboBox.setValue("Все месяцы");
    }

    private void initSortComboBox() {
        sortComboBox.getItems().addAll("Без сортировки", "По возрастанию", "По убыванию");
        sortComboBox.setValue("Без сортировки");
    }

    private void setupListeners() {
        searchNameField.textProperty().addListener((obs, old, val) -> filterData());
        monthFilterComboBox.valueProperty().addListener((obs, old, val) -> filterData());
        sortComboBox.valueProperty().addListener((obs, old, val) -> filterData());
    }

    private void filterData() {
        List<Enterprise> enterprises = enterpriseDao.findAll();

        // Поиск по названию
        String searchText = searchNameField.getText();
        if (searchText != null && !searchText.isEmpty()) {
            enterprises = enterprises.stream()
                    .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Фильтрация по месяцу оплаты
        String selectedMonth = monthFilterComboBox.getValue();
        if (selectedMonth != null && !selectedMonth.equals("Все месяцы")) {
            int monthNumber = getMonthNumber(selectedMonth);
            enterprises = enterprises.stream()
                    .filter(e -> e.getPaymentMonth() == monthNumber)
                    .collect(Collectors.toList());
        }

        // Сортировка по количеству электроэнергии
        String sortValue = sortComboBox.getValue();
        if (sortValue != null) {
            if (sortValue.equals("По возрастанию")) {
                enterprises.sort((e1, e2) -> Integer.compare(e1.getEnergyAmount(), e2.getEnergyAmount()));
            } else if (sortValue.equals("По убыванию")) {
                enterprises.sort((e1, e2) -> Integer.compare(e2.getEnergyAmount(), e1.getEnergyAmount()));
            }
        }

        tableView.getItems().clear();
        tableView.getItems().addAll(enterprises);
    }

    private int getMonthNumber(String monthName) {
        for (int i = 1; i <= 12; i++) {
            if (months[i].equals(monthName)) {
                return i;
            }
        }
        return 0;
    }

    private String getMonthName(int monthNumber) {
        if (monthNumber >= 1 && monthNumber <= 12) {
            return months[monthNumber];
        }
        return "";
    }

    @FXML
    public void onAddClick(ActionEvent event) {
        showAddDialog();
        filterData();
    }

    @FXML
    public void onRemoveClick(ActionEvent event) {
        Enterprise selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для удаления", Alert.AlertType.ERROR);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удаление записи");
        alert.setContentText("Вы действительно хотите удалить предприятие \"" + selected.getName() + "\"?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            enterpriseDao.delete(selected);
            filterData();
            showAlert("Успех", "Запись успешно удалена", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    public void onUpdateClick(ActionEvent event) {
        Enterprise selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для изменения", Alert.AlertType.ERROR);
            return;
        }
        showEditDialog(selected);
        filterData();
    }

    private void showAddDialog() {
        Dialog<Enterprise> dialog = new Dialog<>();
        dialog.setTitle("Добавление предприятия");
        dialog.setHeaderText("Введите данные предприятия");

        TextField codeField = new TextField();
        codeField.setPromptText("Код предприятия");
        TextField nameField = new TextField();
        nameField.setPromptText("Название предприятия");
        TextField energyField = new TextField();
        energyField.setPromptText("Количество электроэнергии");
        ComboBox<String> monthComboBox = new ComboBox<>();
        monthComboBox.getItems().addAll(months[1], months[2], months[3], months[4], months[5], months[6],
                months[7], months[8], months[9], months[10], months[11], months[12]);
        monthComboBox.setValue(months[1]);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("Код предприятия:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Название:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Кол-во электроэнергии:"), 0, 2);
        grid.add(energyField, 1, 2);
        grid.add(new Label("Месяц оплаты:"), 0, 3);
        grid.add(monthComboBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int code = Integer.parseInt(codeField.getText());
                    String name = nameField.getText();
                    if (name.length() > 15) {
                        showAlert("Ошибка", "Название не должно превышать 15 символов", Alert.AlertType.ERROR);
                        return null;
                    }
                    int energy = Integer.parseInt(energyField.getText());
                    int month = getMonthNumber(monthComboBox.getValue());
                    return new Enterprise(code, name, energy, month);
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Код и количество должны быть числами", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(enterprise -> {
            enterpriseDao.save(enterprise);
            showAlert("Успех", "Предприятие успешно добавлено", Alert.AlertType.INFORMATION);
        });
    }

    private void showEditDialog(Enterprise enterprise) {
        Dialog<Enterprise> dialog = new Dialog<>();
        dialog.setTitle("Редактирование предприятия");
        dialog.setHeaderText("Измените данные предприятия");

        TextField codeField = new TextField(String.valueOf(enterprise.getCode()));
        TextField nameField = new TextField(enterprise.getName());
        TextField energyField = new TextField(String.valueOf(enterprise.getEnergyAmount()));
        ComboBox<String> monthComboBox = new ComboBox<>();
        monthComboBox.getItems().addAll(months[1], months[2], months[3], months[4], months[5], months[6],
                months[7], months[8], months[9], months[10], months[11], months[12]);
        monthComboBox.setValue(getMonthName(enterprise.getPaymentMonth()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("Код предприятия:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Название:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Кол-во электроэнергии:"), 0, 2);
        grid.add(energyField, 1, 2);
        grid.add(new Label("Месяц оплаты:"), 0, 3);
        grid.add(monthComboBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    int code = Integer.parseInt(codeField.getText());
                    String name = nameField.getText();
                    if (name.length() > 15) {
                        showAlert("Ошибка", "Название не должно превышать 15 символов", Alert.AlertType.ERROR);
                        return null;
                    }
                    int energy = Integer.parseInt(energyField.getText());
                    int month = getMonthNumber(monthComboBox.getValue());
                    enterprise.setCode(code);
                    enterprise.setName(name);
                    enterprise.setEnergyAmount(energy);
                    enterprise.setPaymentMonth(month);
                    return enterprise;
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Код и количество должны быть числами", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updated -> {
            enterpriseDao.update(updated);
            showAlert("Успех", "Предприятие успешно обновлено", Alert.AlertType.INFORMATION);
        });
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
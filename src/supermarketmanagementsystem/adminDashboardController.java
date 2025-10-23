package supermarketmanagementsystem;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 *
 * @author ASUS
 */
public class adminDashboardController implements Initializable {

    @FXML
    private AnchorPane addProducts_form;

    @FXML
    private AnchorPane main_form;

    @FXML
    private FontAwesomeIcon close;

    @FXML
    private Button minimize;

    @FXML
    private Label username;

    @FXML
    private Button dashboard_btn;

    @FXML
    private Button addProducts_btn;

    @FXML
    private Button employees_btn;

    @FXML
    private Button logout;

    @FXML
    private AnchorPane dashboard_form;

    @FXML
    private Label dashboard_activeEmployees;

    @FXML
    private Label dashboard_IncomeToday;

    @FXML
    private Label dashboard_totalIncome;

    @FXML
    private AreaChart<?, ?> dashboard_chart;

    @FXML
    private TextField addProducts_productID;

    @FXML
    private TextField addProducts_brandName;

    @FXML
    private TextField addProducts_productName;

    @FXML
    private ComboBox<?> addProducts_status;

    @FXML
    private TextField addProducts_price;

    @FXML
    private Button addProducts_addBtn;

    @FXML
    private Button addProducts_updateBtn;

    @FXML
    private Button addProducts_clearBtn;

    @FXML
    private Button addProducts_deleteBtn;

    @FXML
    private TextField addProducts_search;

    @FXML
    private TableView<productData> addProducts_tableView;

    @FXML
    private TableColumn<productData, String> addProducts_col_productID;

    @FXML
    private TableColumn<productData, String> addProducts_col_brandName;

    @FXML
    private TableColumn<productData, String> addProducts_col_productName;

    @FXML
    private TableColumn<productData, String> addProducts_col_status;

    @FXML
    private TableColumn<productData, String> addProducts_col_price;

    @FXML
    private AnchorPane employees_form;

    @FXML
    private TableView<employeeData> employees_tableView;

    @FXML
    private TableColumn<employeeData, String> employees_col_employeeID;

    @FXML
    private TableColumn<employeeData, String> employees_col_password;

    @FXML
    private TableColumn<employeeData, String> employees_col_firstName;

    @FXML
    private TableColumn<employeeData, String> employees_col_lastName;

    @FXML
    private TableColumn<employeeData, String> employees_col_gender;

    @FXML
    private TableColumn<employeeData, String> employees_col_date;

    @FXML
    private TextField employees_employeeID;

    @FXML
    private TextField employees_password;

    @FXML
    private TextField employees_firstName;

    @FXML
    private TextField employees_lastName;

    @FXML
    private ComboBox<?> employees_gender;

    @FXML
    private Button employees_saveBtn;

    @FXML
    private Button employees_updateBtn;

    @FXML
    private Button employees_deleteBtn;

    @FXML
    private Button employees_clearBtn;

    private double x = 0;
    private double y = 0;

    private Connection connect;
    private PreparedStatement prepare;
    private Statement statement;
    private ResultSet result;

    public void addProductAdd() {
        String insertProduct = "INSERT INTO product "
                + "(product_id,brand,product_name,status,price)"
                + "VALUES(?,?,?,?,?)";

        connect = database.connectDb();

        try {
            Alert alert;

            if (addProducts_productID.getText().isEmpty()
                    || addProducts_brandName.getText().isEmpty()
                    || addProducts_productName.getText().isEmpty()
                    || addProducts_status.getSelectionModel().getSelectedItem() == null
                    || addProducts_price.getText().isEmpty()) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez remplir tous les champs");
                alert.showAndWait();
                return;
            }

            String priceText = addProducts_price.getText().trim();

            priceText = priceText.replace(',', '.');

            try {

                double priceValue = Double.parseDouble(priceText);

                if (priceValue <= 0) {
                    alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Le prix doit être supérieur à zéro");
                    alert.showAndWait();
                    return;
                }
            } catch (NumberFormatException e) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("Format de prix invalide. Veuillez saisir uniquement des chiffres (ex: 12.50 ou 12,50)");
                alert.showAndWait();
                return;
            }

            String productID = addProducts_productID.getText().trim();
            if (!productID.matches("^[a-zA-Z0-9]+$")) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("L'ID du produit doit contenir uniquement des lettres et des chiffres");
                alert.showAndWait();
                return;
            }

            if (addProducts_brandName.getText().trim().length() < 2
                    || addProducts_productName.getText().trim().length() < 2) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("La marque et le nom du produit doivent comporter au moins 2 caractères");
                alert.showAndWait();
                return;
            }

            String check = "SELECT product_id FROM product WHERE product_id = ?";

            prepare = connect.prepareStatement(check);
            prepare.setString(1, productID);
            result = prepare.executeQuery();

            if (result.next()) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("Produit ID: " + productID + " existe déjà!");
                alert.showAndWait();
            } else {

                prepare = connect.prepareStatement(insertProduct);
                prepare.setString(1, productID);
                prepare.setString(2, addProducts_brandName.getText().trim());
                prepare.setString(3, addProducts_productName.getText().trim());
                prepare.setString(4, (String) addProducts_status.getSelectionModel().getSelectedItem());

                prepare.setString(5, priceText);

                prepare.executeUpdate();

                alert = new Alert(AlertType.INFORMATION);
                alert.setTitle("Information Message");
                alert.setHeaderText(null);
                alert.setContentText("Produit ajouté avec succès!");
                alert.showAndWait();

                addProductsShowData();
                addProductsClear();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur lors de l'ajout du produit: " + e.getMessage());
        } finally {

            try {
                if (result != null) {
                    result.close();
                }
                if (prepare != null) {
                    prepare.close();
                }
                if (statement != null) {
                    statement.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void initializeInputValidation() {

        addProducts_price.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }

            if (!newValue.isEmpty()) {

                if (!newValue.matches("^\\d*[.,]?\\d*$")) {

                    addProducts_price.setText(oldValue);
                }

                long countDots = newValue.chars().filter(ch -> ch == '.').count();
                long countCommas = newValue.chars().filter(ch -> ch == ',').count();

                if (countDots + countCommas > 1) {
                    addProducts_price.setText(oldValue);
                }
            }
        });

        addProducts_productID.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                return;
            }

            if (!newValue.isEmpty() && !newValue.matches("^[a-zA-Z0-9]*$")) {
                addProducts_productID.setText(oldValue);
            }
        });
    }

    public void dashboardDisplayActiveEmployees() {

        String sql = "SELECT COUNT(id) FROM employee";

        connect = database.connectDb();

        int countE = 0;

        try {
            statement = connect.createStatement();
            result = statement.executeQuery(sql);

            if (result.next()) {
                countE = result.getInt("COUNT(id)");
            }
            dashboard_activeEmployees.setText(String.valueOf(countE));

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void dashboardDisplayIncomeToday() {
        Date date = new Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        String sql = "SELECT SUM(total) FROM customer_receipt WHERE date = '"
                + sqlDate + "'";

        double sumT = 0;

        connect = database.connectDb();

        try {
            statement = connect.createStatement();
            result = statement.executeQuery(sql);

            if (result.next()) {
                sumT = result.getDouble("SUM(total)");
            }
            dashboard_IncomeToday.setText("(Ar)" + String.valueOf(sumT));

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void dashboardTotalIcome() {

        String sql = "SELECT SUM(total) FROM customer_receipt";

        double sumTI = 0;

        connect = database.connectDb();

        try {
            statement = connect.createStatement();
            result = statement.executeQuery(sql);

            if (result.next()) {
                sumTI = result.getDouble("SUM(total)");

            }
            dashboard_totalIncome.setText("(Ar)" + String.valueOf(sumTI));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dashboardChart() {
        dashboard_chart.getData().clear();

        String sql = "SELECT date, SUM(total) FROM customer_receipt GROUP BY date ORDER BY TIMESTAMP(date) ASC LIMIT 9";

        connect = database.connectDb();
        try {

            XYChart.Series chart = new XYChart.Series();

            prepare = connect.prepareStatement(sql);
            result = prepare.executeQuery();

            while (result.next()) {
                chart.getData().add(new XYChart.Data(result.getString(1), result.getDouble(2)));
            }

            dashboard_chart.getData().add(chart);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addProductsUpdate() {
        // Fixing the SQL statement - this was badly formatted before
        String updateProduct = "UPDATE product SET "
                + "brand = '" + addProducts_brandName.getText() + "', "
                + "product_name = '" + addProducts_productName.getText() + "', "
                + "status = '" + addProducts_status.getSelectionModel().getSelectedItem() + "', "
                + "price = '" + addProducts_price.getText() + "' "
                + "WHERE product_id = '" + addProducts_productID.getText() + "'";

        connect = database.connectDb();

        try {
            Alert alert;

            if (addProducts_productID.getText().isEmpty()
                    || addProducts_brandName.getText().isEmpty()
                    || addProducts_productName.getText().isEmpty()
                    || addProducts_status.getSelectionModel().getSelectedItem() == null
                    || addProducts_price.getText().isEmpty()) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez remplir tous les champs");
                alert.showAndWait();
            } else {
                alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Confirmation");
                alert.setHeaderText(null);
                alert.setContentText("Êtes-vous sûr de vouloir mettre à jour le produit ID: "
                        + addProducts_productID.getText() + "?");

                Optional<ButtonType> option = alert.showAndWait();

                if (option.get().equals(ButtonType.OK)) {
                    statement = connect.createStatement();
                    statement.executeUpdate(updateProduct);

                    alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Information");
                    alert.setHeaderText(null);
                    alert.setContentText("Mis à jour avec succès!");
                    alert.showAndWait();

                    addProductsShowData();
                    addProductsClear();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur lors de la mise à jour du produit: " + e.getMessage());
        }
    }

    // New method to handle delete operations
    public void addProductsDelete() {
        String deleteProduct = "DELETE FROM product WHERE product_id = ?";

        connect = database.connectDb();
        try {
            Alert alert;

            if (addProducts_productID.getText().isEmpty()) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez sélectionner un produit à supprimer");
                alert.showAndWait();
            } else {
                alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Confirmation");
                alert.setHeaderText(null);
                alert.setContentText("Êtes-vous sûr de vouloir supprimer le produit ID: "
                        + addProducts_productID.getText() + "?");

                Optional<ButtonType> option = alert.showAndWait();

                if (option.get().equals(ButtonType.OK)) {
                    prepare = connect.prepareStatement(deleteProduct);
                    prepare.setString(1, addProducts_productID.getText());
                    prepare.executeUpdate();

                    alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Information");
                    alert.setHeaderText(null);
                    alert.setContentText("Supprimé avec succès!");
                    alert.showAndWait();

                    addProductsShowData();
                    addProductsClear();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur lors de la suppression du produit: " + e.getMessage());
        }
    }

    // Helper method to show error alerts
    private void showErrorAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void addProductsClear() {
        addProducts_productID.setText("");
        addProducts_brandName.setText("");
        addProducts_productName.setText("");
        addProducts_status.getSelectionModel().clearSelection();
        addProducts_price.setText("");
    }

    private String[] statusList = {"Disponible", "Non Disponible"};

    public void addProductsStatusList() {
        List<String> listS = new ArrayList<>();

        for (String data : statusList) {
            listS.add(data);
        }

        ObservableList statusData = FXCollections.observableArrayList(listS);
        addProducts_status.setItems(statusData);
    }

    public void addProductsSearch() {
        FilteredList<productData> filter = new FilteredList<>(addProductsList, e -> true);

        addProducts_search.textProperty().addListener((Observable, oldValue, newValue) -> {

            filter.setPredicate(predicateProductData -> {

                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String searchKey = newValue.toLowerCase();

                if (predicateProductData.getProductId().toLowerCase().contains(searchKey)) {
                    return true;
                } else if (predicateProductData.getBrand().toLowerCase().contains(searchKey)) {
                    return true;
                } else if (predicateProductData.getStatus().toLowerCase().contains(searchKey)) {
                    return true;
                } else if (predicateProductData.getProductName().toLowerCase().contains(searchKey)) {
                    return true;
                } else if (predicateProductData.getPrice().toString().contains(searchKey)) {
                    return true;
                } else {
                    return false;
                }

            });
        });

        SortedList<productData> sortList = new SortedList<>(filter);

        sortList.comparatorProperty().bind(addProducts_tableView.comparatorProperty());
        addProducts_tableView.setItems(sortList);

    }

    public ObservableList<productData> addProductsListData() {
        ObservableList<productData> prodList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM product";

        connect = database.connectDb();

        try {
            productData prod;

            prepare = connect.prepareStatement(sql);
            result = prepare.executeQuery();

            while (result.next()) {
                prod = new productData(
                        result.getString("product_id"),
                        result.getString("brand"),
                        result.getString("product_name"),
                        result.getString("status"),
                        result.getDouble("price")
                );

                prodList.add(prod);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
                if (prepare != null) {
                    prepare.close();
                }
                if (connect != null) {
                    connect.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return prodList;
    }

    private ObservableList<productData> addProductsList;

    public void addProductsShowData() {
        addProductsList = addProductsListData();

        addProducts_col_productID.setCellValueFactory(new PropertyValueFactory<>("productId"));
        addProducts_col_brandName.setCellValueFactory(new PropertyValueFactory<>("brand"));
        addProducts_col_productName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        addProducts_col_status.setCellValueFactory(new PropertyValueFactory<>("status"));
        addProducts_col_price.setCellValueFactory(new PropertyValueFactory<>("price"));

        addProducts_tableView.setItems(addProductsList);
    }

    public void addProductsSelect() {
        productData prod = addProducts_tableView.getSelectionModel().getSelectedItem();
        int num = addProducts_tableView.getSelectionModel().getSelectedIndex();

        if ((num - 1) < -1) {
            return;
        }

        addProducts_productID.setText(prod.getProductId());
        addProducts_brandName.setText(prod.getBrand());
        addProducts_productName.setText(prod.getProductName());
        addProducts_price.setText(String.valueOf(prod.getPrice()));

        // Added missing status selection
        String status = prod.getStatus();
        for (int i = 0; i < addProducts_status.getItems().size(); i++) {
            if (addProducts_status.getItems().get(i).toString().equals(status)) {
                addProducts_status.getSelectionModel().select(i);
                break;
            }
        }
    }

    public ObservableList<employeeData> employeesListData() {

        ObservableList<employeeData> emData = FXCollections.observableArrayList();
        String sql = "SELECT * FROM employee";

        connect = database.connectDb();

        try {

            employeeData employeeD;

            prepare = connect.prepareStatement(sql);
            result = prepare.executeQuery();

            while (result.next()) {

                employeeD = new employeeData(result.getString("employee_id"),
                        result.getString("password"),
                        result.getString("firstName"),
                        result.getString("lastName"),
                        result.getString("gender"),
                        result.getDate("date"));
                emData.add(employeeD);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return emData;

    }

    private void setupEmployeeFieldsValidation() {
        // Validation pour employee_id (lettres et chiffres uniquement)
        employees_employeeID.textProperty().addListener((observable, oldValue, newValue) -> {
            String pattern = "^[a-zA-Z0-9]*$";
            if (!newValue.matches(pattern)) {
                employees_employeeID.setText(oldValue);
            }
        });

        
        employees_firstName.textProperty().addListener((observable, oldValue, newValue) -> {
            String pattern = "^[a-zA-Z]*$";
            if (!newValue.matches(pattern)) {
                employees_firstName.setText(oldValue);
            }
        });

       
        employees_lastName.textProperty().addListener((observable, oldValue, newValue) -> {
            String pattern = "^[a-zA-Z]*$";
            if (!newValue.matches(pattern)) {
                employees_lastName.setText(oldValue);
            }
        });
    }

    public void employeesSave() {
        Date date = new Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        String insertEmployee = "INSERT INTO employee "
                + "(employee_id, password, firstName, lastName, gender, date) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        connect = database.connectDb();
        try {
            Alert alert;
            if (employees_employeeID.getText().isEmpty()
                    || employees_password.getText().isEmpty()
                    || employees_firstName.getText().isEmpty()
                    || employees_lastName.getText().isEmpty()
                    || employees_gender.getSelectionModel().getSelectedItem() == null) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez remplir tous les champs");
                alert.showAndWait();
            } else {
                String checkExist = "SELECT employee_id FROM employee WHERE employee_id = '"
                        + employees_employeeID.getText() + "'";
                statement = connect.createStatement();
                result = statement.executeQuery(checkExist);
                if (result.next()) {
                    alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Erreur");
                    alert.setHeaderText(null);
                    alert.setContentText("Employee ID: " + employees_employeeID.getText() + " existe déjà!");
                    alert.showAndWait();
                } else {
                    prepare = connect.prepareStatement(insertEmployee);
                    prepare.setString(1, employees_employeeID.getText());
                    prepare.setString(2, employees_password.getText());
                    prepare.setString(3, employees_firstName.getText());
                    prepare.setString(4, employees_lastName.getText());
                    prepare.setString(5, (String) employees_gender.getSelectionModel().getSelectedItem());
                    prepare.setString(6, String.valueOf(sqlDate));
                    prepare.executeUpdate();
                    alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Information Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Employé ajouté avec succès!");
                    alert.showAndWait();
                    employeesShowListData();
                    employeesReset();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String[] genderList = {"Homme", "Femme", "Autre"};

    public void employeeGender() {
        List<String> genderL = new ArrayList<>();

        for (String data : genderList) {
            genderL.add(data);
        }

        ObservableList listG = FXCollections.observableArrayList(genderL);
        employees_gender.setItems(listG);
    }

    public void employeesUpdate() {
        String updateEmployee = "UPDATE employee SET password = '"
                + employees_password.getText() + "', firstName = '"
                + employees_firstName.getText() + "', lastName = '"
                + employees_lastName.getText() + "', gender = '"
                + employees_gender.getSelectionModel().getSelectedItem()
                + "'WHERE employee_id = '" + employees_employeeID.getText() + "'";

        connect = database.connectDb();

        try {
            Alert alert;

            if (employees_employeeID.getText().isEmpty()
                    || employees_password.getText().isEmpty()
                    || employees_firstName.getText().isEmpty()
                    || employees_lastName.getText().isEmpty()
                    || employees_gender.getSelectionModel().getSelectedItem() == null) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez remplir tous les champs");
                alert.showAndWait();
            } else {

                alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Confirmation");
                alert.setHeaderText(null);
                alert.setContentText("Êtes-vous sûr de vouloir mettre à jour l'employé ID: "
                        + employees_employeeID.getText() + "?");

                Optional<ButtonType> option = alert.showAndWait();

                if (option.get().equals(ButtonType.OK)) {
                    statement = connect.createStatement();
                    statement.executeUpdate(updateEmployee);

                    alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Information");
                    alert.setHeaderText(null);
                    alert.setContentText("Employé mis à jour avec succès!");
                    alert.showAndWait();

                    employeesShowListData();
                    employeesReset();
                } else {
                    return;
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void employeesDelete() {
        String deleteEmployee = "DELETE FROM employee WHERE employee_id = '"
                + employees_employeeID.getText() + "'";

        connect = database.connectDb();

        try {
            Alert alert;

            if (employees_employeeID.getText().isEmpty()
                    || employees_password.getText().isEmpty()
                    || employees_firstName.getText().isEmpty()
                    || employees_lastName.getText().isEmpty()
                    || employees_gender.getSelectionModel().getSelectedItem() == null) {
                alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez remplir tous les champs");
                alert.showAndWait();
            } else {
                alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Confirmation");
                alert.setHeaderText(null);
                alert.setContentText("Êtes-vous sûr de vouloir supprimer l'employé ID: "
                        + employees_employeeID.getText() + "?");

                Optional<ButtonType> option = alert.showAndWait();

                if (option.get().equals(ButtonType.OK)) {
                    statement = connect.createStatement();
                    statement.executeUpdate(deleteEmployee);

                    alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Information");
                    alert.setHeaderText(null);
                    alert.setContentText("Employé supprimé avec succès!");
                    alert.showAndWait();

                    employeesShowListData();
                    employeesReset();
                } else {
                    return;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void employeesReset() {

        employees_employeeID.setText("");
        employees_password.setText("");
        employees_firstName.setText("");
        employees_lastName.setText("");
        employees_gender.getSelectionModel().clearSelection();

    }

    private ObservableList<employeeData> employeesList;

    public void employeesShowListData() {
        employeesList = employeesListData();

        employees_col_employeeID.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        employees_col_password.setCellValueFactory(new PropertyValueFactory<>("password"));
        employees_col_firstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        employees_col_lastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        employees_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        employees_col_date.setCellValueFactory(new PropertyValueFactory<>("date"));

        employees_tableView.setItems(employeesList);
    }

    public void employeesSelect() {
        employeeData employeeD = employees_tableView.getSelectionModel().getSelectedItem();
        int num = employees_tableView.getSelectionModel().getSelectedIndex();

        if ((num - 1) < -1) {
            return;
        }

        employees_employeeID.setText(employeeD.getEmployeeId());
        employees_password.setText(employeeD.getPassword());
        employees_firstName.setText(employeeD.getFirstName());
        employees_lastName.setText(employeeD.getLastName());
    }

    public void logout() {
        try {
            Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Message");
            alert.setHeaderText(null);
            alert.setContentText("Est-vous sûr de vouloir vous déconnecter?");

            Optional<ButtonType> option = alert.showAndWait();

            if (option.get().equals(ButtonType.OK)) {
                logout.getScene().getWindow().hide();

                Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
                Stage stage = new Stage();
                Scene scene = new Scene(root);

                root.setOnMousePressed((MouseEvent event) -> {
                    x = event.getSceneX();
                    y = event.getSceneY();
                });

                root.setOnMouseDragged((MouseEvent event) -> {
                    stage.setX(event.getScreenX() - x);
                    stage.setY(event.getScreenY() - y);
                    stage.setOpacity(.8);
                });

                root.setOnMouseReleased((MouseEvent event) -> {
                    stage.setOpacity(1);
                });

                stage.initStyle(StageStyle.TRANSPARENT);
                stage.setScene(scene);
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur lors de la déconnexion: " + e.getMessage());
        }
    }

    public void displayUsername() {
        username.setText(getData.username);
    }

    public void defaultNavBtn() {

        dashboard_btn.setStyle("-fx-background-color:linear-gradient(to top right, #ff0f0f, #b11c1c);");
    }

    public void switchForm(ActionEvent event) {
        if (event.getSource() == dashboard_btn) {
            dashboard_form.setVisible(true);
            addProducts_form.setVisible(false);
            employees_form.setVisible(false);

            dashboard_btn.setStyle("-fx-background-color:linear-gradient(to top right, #ff0f0f, #b11c1c);");
            addProducts_btn.setStyle("-fx-background-color:transparent");
            employees_btn.setStyle("-fx-background-color:transparent");

            dashboardDisplayActiveEmployees();
            dashboardDisplayIncomeToday();
            dashboardTotalIcome();
            dashboardChart();

        } else if (event.getSource() == addProducts_btn) {
            dashboard_form.setVisible(false);
            addProducts_form.setVisible(true);
            employees_form.setVisible(false);

            dashboard_btn.setStyle("-fx-background-color:transparent");
            addProducts_btn.setStyle("-fx-background-color:linear-gradient(to top right, #ff0f0f, #b11c1c);");
            employees_btn.setStyle("-fx-background-color:transparent");

            addProductsShowData();
            addProductsStatusList();
            addProductsSearch();

        } else if (event.getSource() == employees_btn) {
            dashboard_form.setVisible(false);
            addProducts_form.setVisible(false);
            employees_form.setVisible(true);

            dashboard_btn.setStyle("-fx-background-color:transparent");
            addProducts_btn.setStyle("-fx-background-color:transparent");
            employees_btn.setStyle("-fx-background-color:linear-gradient(to top right, #ff0f0f, #b11c1c);");

            employeesShowListData();
        }
    }

    public void close() {
        System.exit(0);
    }

    public void minimize() {
        Stage stage = (Stage) main_form.getScene().getWindow();
        stage.setIconified(true);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        displayUsername();
        defaultNavBtn();
        initializeInputValidation();
        setupEmployeeFieldsValidation();

        dashboardDisplayActiveEmployees();
        dashboardDisplayIncomeToday();
        dashboardTotalIcome();
        dashboardChart();

        addProductsShowData();
        addProductsStatusList();

        employeesShowListData();
        employeeGender();

        
        addProducts_addBtn.setOnAction(event -> addProductAdd());
        addProducts_updateBtn.setOnAction(event -> addProductsUpdate());
        addProducts_deleteBtn.setOnAction(event -> addProductsDelete());
        addProducts_clearBtn.setOnAction(event -> addProductsClear());

        
        addProducts_tableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                addProductsSelect();
            }
        });
    }
}

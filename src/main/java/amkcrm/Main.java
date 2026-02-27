package com.amkcrm;

import com.amkcrm.dao.ClientDAO;
import com.amkcrm.dao.OrderDAO;
import com.amkcrm.models.Client;
import com.amkcrm.models.Order;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    private TableView<Client> clientTable = new TableView<>();
    private TableView<Order> orderTable = new TableView<>();
    private ObservableList<Client> clientList = FXCollections.observableArrayList();
    private ObservableList<Order> orderList = FXCollections.observableArrayList();

    private Button clientsBtn;
    private Button ordersBtn;

    private VBox clientsLayout;
    private VBox ordersLayout;

    @Override
    public void start(Stage primaryStage) {

        // ================= SIDEBAR =================
        VBox sidebar = new VBox();
        sidebar.setSpacing(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(220);
        sidebar.getStyleClass().add("sidebar");

        Label logo = new Label("AMK CRM");
        logo.getStyleClass().add("logo");

        clientsBtn = new Button("Clients");
        ordersBtn = new Button("Orders");
        clientsBtn.setPrefWidth(180);
        ordersBtn.setPrefWidth(180);

        clientsBtn.getStyleClass().addAll("menu-btn", "active-btn");
        ordersBtn.getStyleClass().add("menu-btn");

        sidebar.getChildren().addAll(logo, clientsBtn, ordersBtn);

        // ================= CLIENT TABLE =================
        setupClientTable();

        // ================= SEARCH FIELD =================
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                clientList.setAll(ClientDAO.getAllClients());
            } else {
                clientList.setAll(ClientDAO.searchClients(newVal));
            }
        });

        // ================= STAT CARDS =================
        HBox statsBox = new HBox(20);
        Label totalClientsLabel = new Label(String.valueOf(clientList.size()));
        VBox totalClientsCard = createStatCard("Total Clients", totalClientsLabel);

        Label activeOrdersLabel = new Label("0");
        VBox ordersCard = createStatCard("Active Orders", activeOrdersLabel);

        statsBox.getChildren().addAll(totalClientsCard, ordersCard);

        // ================= FORM =================
        TextField nameField = new TextField();
        nameField.setPromptText("Имя");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");

        TextField addressField = new TextField();
        addressField.setPromptText("Адрес");

        Button addButton = new Button("Добавить");
        addButton.getStyleClass().add("add-btn");

        addButton.setOnAction(e -> {
            String name = nameField.getText();
            String phone = phoneField.getText();
            String address = addressField.getText();

            if (!name.isEmpty() && !phone.isEmpty() && !address.isEmpty()) {
                Client client = new Client(name, phone, address);
                ClientDAO.addClient(client);
                clientList.setAll(ClientDAO.getAllClients());
                totalClientsLabel.setText(String.valueOf(clientList.size()));
                nameField.clear();
                phoneField.clear();
                addressField.clear();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Заполните все поля!");
                alert.showAndWait();
            }
        });

        HBox form = new HBox(10, nameField, phoneField, addressField, addButton);

        // ================= CLIENT LAYOUT =================
        clientsLayout = new VBox(20, statsBox, searchField, clientTable, form);
        clientsLayout.setPadding(new Insets(25));
        clientsLayout.getStyleClass().add("center-content");

        // ================= ORDER TABLE + LAYOUT =================
        setupOrderTable();

        // Статистика заказов
        HBox orderStatsBox = new HBox(20);
        Label totalOrdersLabel = new Label(String.valueOf(orderList.size()));
        VBox totalOrdersCard = createStatCard("Всего заказов", totalOrdersLabel);

        long installmentCount = orderList.stream().filter(Order::isInstallment).count();
        Label installmentLabel = new Label(String.valueOf(installmentCount));
        VBox installmentCard = createStatCard("С рассрочкой", installmentLabel);

        orderStatsBox.getChildren().addAll(totalOrdersCard, installmentCard);

        // Форма создания заказа
        ComboBox<Client> clientComboBox = new ComboBox<>();
        clientComboBox.setItems(clientList);
        clientComboBox.setPromptText("Выберите клиента");
        clientComboBox.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getPhone() + ")");
            }
        });
        clientComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getPhone() + ")");
            }
        });

        TextField orderAddressField = new TextField();
        orderAddressField.setPromptText("Адрес объекта");

        TextField facadeAreaField = new TextField();
        facadeAreaField.setPromptText("Площадь фасада (кв.м)");

        CheckBox montageCheck = new CheckBox("Монтаж");
        CheckBox insulationCheck = new CheckBox("Утепление");
        CheckBox installmentCheck = new CheckBox("Рассрочка");

        HBox checkboxes = new HBox(15, montageCheck, insulationCheck, installmentCheck);
        checkboxes.setPadding(new Insets(5, 0, 0, 0));

        Button addOrderButton = new Button("Создать заказ");
        addOrderButton.getStyleClass().add("add-btn");

        addOrderButton.setOnAction(e -> {
            Client selectedClient = clientComboBox.getValue();
            String objAddress = orderAddressField.getText();
            String facadeText = facadeAreaField.getText();

            if (selectedClient == null || objAddress.isEmpty() || facadeText.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Заполните все обязательные поля!");
                alert.showAndWait();
                return;
            }

            double facadeArea;
            try {
                facadeArea = Double.parseDouble(facadeText);
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Площадь фасада должна быть числом!");
                alert.showAndWait();
                return;
            }

            Order order = new Order(
                    selectedClient.getId(),
                    objAddress,
                    facadeArea,
                    montageCheck.isSelected(),
                    insulationCheck.isSelected(),
                    installmentCheck.isSelected()
            );

            OrderDAO.addOrder(order);
            orderList.setAll(OrderDAO.getAllOrders());
            totalOrdersLabel.setText(String.valueOf(orderList.size()));
            long newInstallmentCount = orderList.stream().filter(Order::isInstallment).count();
            installmentLabel.setText(String.valueOf(newInstallmentCount));

            // Очистка формы
            clientComboBox.setValue(null);
            orderAddressField.clear();
            facadeAreaField.clear();
            montageCheck.setSelected(false);
            insulationCheck.setSelected(false);
            installmentCheck.setSelected(false);
        });

        HBox orderFormRow1 = new HBox(10, clientComboBox, orderAddressField, facadeAreaField);
        HBox orderFormRow2 = new HBox(10, checkboxes, addOrderButton);
        orderFormRow2.setPadding(new Insets(5, 0, 0, 0));

        VBox orderForm = new VBox(10, orderFormRow1, orderFormRow2);

        ordersLayout = new VBox(20, orderStatsBox, orderTable, orderForm);
        ordersLayout.setPadding(new Insets(25));
        ordersLayout.getStyleClass().add("center-content");

        // ================= MAIN LAYOUT =================
        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(clientsLayout);

        Scene scene = new Scene(root, 1100, 650);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("AMK CRM System");
        primaryStage.show();

        // ================= BUTTON ACTIONS =================
        clientsBtn.setOnAction(e -> switchView("clients", root, totalOrdersLabel, installmentLabel));
        ordersBtn.setOnAction(e -> switchView("orders", root, totalOrdersLabel, installmentLabel));
    }

    // ================= SWITCH VIEW =================
    private void switchView(String view, BorderPane root, Label totalOrdersLabel, Label installmentLabel) {
        if (view.equals("clients")) {
            clientList.setAll(ClientDAO.getAllClients());
            root.setCenter(clientsLayout);
            clientsBtn.getStyleClass().add("active-btn");
            ordersBtn.getStyleClass().remove("active-btn");
        } else {
            orderList.setAll(OrderDAO.getAllOrders());
            totalOrdersLabel.setText(String.valueOf(orderList.size()));
            long installmentCount = orderList.stream().filter(Order::isInstallment).count();
            installmentLabel.setText(String.valueOf(installmentCount));
            root.setCenter(ordersLayout);
            ordersBtn.getStyleClass().add("active-btn");
            clientsBtn.getStyleClass().remove("active-btn");
        }
    }

    // ================= CLIENT TABLE SETUP =================
    private void setupClientTable() {
        TableColumn<Client, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Client, String> nameCol = new TableColumn<>("Имя");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Client, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Client, String> addressCol = new TableColumn<>("Адрес");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));

        TableColumn<Client, String> createdCol = new TableColumn<>("Создано");
        createdCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        TableColumn<Client, Void> deleteCol = new TableColumn<>("Delete");
        deleteCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("X");

            {
                deleteBtn.getStyleClass().add("delete-btn");
                deleteBtn.setOnAction(event -> {
                    Client client = getTableView().getItems().get(getIndex());
                    ClientDAO.deleteClient(client.getId());
                    clientList.setAll(ClientDAO.getAllClients());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        clientTable.getColumns().addAll(idCol, nameCol, phoneCol, addressCol, createdCol, deleteCol);
        clientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        clientList.setAll(ClientDAO.getAllClients());
        clientTable.setItems(clientList);
    }

    // ================= ORDER TABLE SETUP =================
    private void setupOrderTable() {
        TableColumn<Order, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Order, Integer> clientCol = new TableColumn<>("Client ID");
        clientCol.setCellValueFactory(new PropertyValueFactory<>("clientId"));

        TableColumn<Order, String> addressCol = new TableColumn<>("Адрес объекта");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("objectAddress"));

        TableColumn<Order, Double> facadeCol = new TableColumn<>("Площадь (м²)");
        facadeCol.setCellValueFactory(new PropertyValueFactory<>("facadeArea"));

        TableColumn<Order, String> montageCol = new TableColumn<>("Монтаж");
        montageCol.setCellValueFactory(new PropertyValueFactory<>("needsMontageDisplay"));

        TableColumn<Order, String> insulationCol = new TableColumn<>("Утепление");
        insulationCol.setCellValueFactory(new PropertyValueFactory<>("needsInsulationDisplay"));

        TableColumn<Order, String> installmentCol = new TableColumn<>("Рассрочка");
        installmentCol.setCellValueFactory(new PropertyValueFactory<>("installmentDisplay"));

        TableColumn<Order, String> createdCol = new TableColumn<>("Создано");
        createdCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        TableColumn<Order, Void> deleteCol = new TableColumn<>("Удалить");
        deleteCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("X");

            {
                deleteBtn.getStyleClass().add("delete-btn");
                deleteBtn.setOnAction(event -> {
                    Order order = getTableView().getItems().get(getIndex());
                    OrderDAO.deleteOrder(order.getId());
                    orderList.setAll(OrderDAO.getAllOrders());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        orderTable.getColumns().addAll(idCol, clientCol, addressCol, facadeCol, montageCol, insulationCol, installmentCol, createdCol, deleteCol);
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        orderList.setAll(OrderDAO.getAllOrders());
        orderTable.setItems(orderList);
    }

    // ================= CARD METHOD =================
    private VBox createStatCard(String title, Label valueLabel) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.getStyleClass().add("stat-card");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        valueLabel.getStyleClass().add("stat-value");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
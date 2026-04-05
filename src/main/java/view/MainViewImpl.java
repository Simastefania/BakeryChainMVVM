package view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import viewmodel.MainViewModel;

public class MainViewImpl extends VBox {

    private final MainViewModel viewModel;

    private final ListView<String> bakeryListView = new ListView<>();
    private final ListView<String> cakeListView = new ListView<>();
    private final ListView<String> stockListView = new ListView<>();
    private final ListView<String> filterStockListView = new ListView<>();

    private final TextField bakeryIdField = new TextField();
    private final TextField bakeryNameField = new TextField();
    private final TextField bakeryAddressField = new TextField();

    private final TextField cakeIdField = new TextField();
    private final TextField cakeNameField = new TextField();
    private final TextField cakePriceField = new TextField();
    private final TextField cakeImagePathField = new TextField();
    private final ImageView cakeImageView = new ImageView();


    private final TextField stockBakeryIdField = new TextField();
    private final TextField stockQuantityField = new TextField();
    private final TextField stockExpiryDateField = new TextField();
    private final CheckBox stockAvailableCheckBox = new CheckBox("Available");

    private final TextField searchCakeNameField = new TextField();
    private final TextField filterBakeryIdField = new TextField();

    private final Label messageLabel = new Label();

    private final Button addBakeryButton = new Button("Add Bakery");
    private final Button updateBakeryButton = new Button("Update Bakery");
    private final Button deleteBakeryButton = new Button("Delete Bakery");

    private final Button addCakeButton = new Button("Add Cake");
    private final Button updateCakeButton = new Button("Update Cake");
    private final Button deleteCakeButton = new Button("Delete Cake");

    private final Button searchCakeButton = new Button("Search Cake");
    private final Button filterAvailableButton = new Button("Filter Available");
    private final Button filterValidButton = new Button("Filter Valid");
    private final Button showAllCakesButton = new Button("Show All Cakes");
    private final Button refreshButton = new Button("Refresh");

    public MainViewImpl() {
        this.viewModel = new MainViewModel();
        cakeImageView.setFitWidth(220);
        cakeImageView.setFitHeight(160);
        cakeImageView.setPreserveRatio(true);

        setSpacing(20);
        setPadding(new Insets(20));

        Label titleLabel = new Label("Bakery Chain - MVVM");

        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(createBakeryTab());
        tabPane.getTabs().add(createCakeTab());
        tabPane.getTabs().add(createFilterTab());

        getChildren().addAll(titleLabel, tabPane, messageLabel);

        bindFields();
        bindLists();
        bindSelections();
        bindButtons();
    }

    private Tab createBakeryTab() {
        Tab tab = new Tab("Bakeries");
        tab.setClosable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Bakery ID:"), 0, 0);
        form.add(bakeryIdField, 1, 0);

        form.add(new Label("Name:"), 0, 1);
        form.add(bakeryNameField, 1, 1);

        form.add(new Label("Address:"), 0, 2);
        form.add(bakeryAddressField, 1, 2);

        HBox buttons = new HBox(10, addBakeryButton, updateBakeryButton, deleteBakeryButton);

        VBox content = new VBox(10,
                form,
                buttons,
                new Label("Bakeries:"),
                bakeryListView
        );

        tab.setContent(content);
        return tab;
    }

    private Tab createCakeTab() {
        Tab tab = new Tab("Cakes");
        tab.setClosable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Cake ID:"), 0, 0);
        form.add(cakeIdField, 1, 0);

        form.add(new Label("Cake Name:"), 0, 1);
        form.add(cakeNameField, 1, 1);

        form.add(new Label("Price:"), 0, 2);
        form.add(cakePriceField, 1, 2);

        form.add(new Label("Image Path:"), 0, 3);
        form.add(cakeImagePathField, 1, 3);

        form.add(new Label("Bakery ID:"), 0, 4);
        form.add(stockBakeryIdField, 1, 4);

        form.add(new Label("Quantity:"), 0, 5);
        form.add(stockQuantityField, 1, 5);

        form.add(new Label("Expiry Date (yyyy-MM-dd):"), 0, 6);
        form.add(stockExpiryDateField, 1, 6);

        form.add(stockAvailableCheckBox, 1, 7);

        cakeIdField.setDisable(true);

        addCakeButton.setPrefWidth(120);
        updateCakeButton.setPrefWidth(120);
        deleteCakeButton.setPrefWidth(120);

        HBox buttons = new HBox(10, addCakeButton, updateCakeButton, deleteCakeButton);

        cakeImageView.setFitWidth(220);
        cakeImageView.setFitHeight(160);
        cakeImageView.setPreserveRatio(true);
        cakeImageView.setStyle("-fx-border-color: black; -fx-border-width: 1;");

        cakeListView.setPrefHeight(220);
        cakeListView.setPrefWidth(350);

        stockListView.setPrefHeight(180);
        stockListView.setPrefWidth(350);

        VBox left = new VBox(12,
                form,
                buttons,
                new Label("Cake image:"),
                cakeImageView
        );

        VBox right = new VBox(12,
                new Label("Cakes:"),
                cakeListView,
                new Label("Stocks:"),
                stockListView
        );

        HBox root = new HBox(30, left, right);
        root.setPadding(new Insets(10));

        tab.setContent(root);
        return tab;
    }

    private Tab createFilterTab() {
        Tab tab = new Tab("Search / Filter");
        tab.setClosable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Search cake by name:"), 0, 0);
        form.add(searchCakeNameField, 1, 0);
        form.add(searchCakeButton, 2, 0);

        form.add(new Label("Bakery ID for filters:"), 0, 1);
        form.add(filterBakeryIdField, 1, 1);

        HBox buttons = new HBox(10,
                filterAvailableButton,
                filterValidButton,
                showAllCakesButton,
                refreshButton
        );

        VBox content = new VBox(10,
                form,
                buttons,
                new Label("Filtered stocks:"),
                filterStockListView
        );

        tab.setContent(content);
        return tab;
    }

    private void bindFields() {
        bakeryIdField.textProperty().bindBidirectional(viewModel.bakeryIdProperty());
        bakeryNameField.textProperty().bindBidirectional(viewModel.bakeryNameProperty());
        bakeryAddressField.textProperty().bindBidirectional(viewModel.bakeryAddressProperty());

        cakeIdField.textProperty().bindBidirectional(viewModel.cakeIdProperty());
        cakeNameField.textProperty().bindBidirectional(viewModel.cakeNameProperty());
        cakePriceField.textProperty().bindBidirectional(viewModel.cakePriceProperty());
        cakeImagePathField.textProperty().bindBidirectional(viewModel.cakeImagePathProperty());

        cakeImageView.imageProperty().bind(viewModel.displayedCakeImageProperty());
        stockBakeryIdField.textProperty().bindBidirectional(viewModel.stockBakeryIdProperty());
        stockQuantityField.textProperty().bindBidirectional(viewModel.stockQuantityProperty());
        stockExpiryDateField.textProperty().bindBidirectional(viewModel.stockExpiryDateProperty());
        stockAvailableCheckBox.selectedProperty().bindBidirectional(viewModel.stockAvailableProperty());

        searchCakeNameField.textProperty().bindBidirectional(viewModel.searchCakeNameProperty());
        filterBakeryIdField.textProperty().bindBidirectional(viewModel.filterBakeryIdProperty());

        messageLabel.textProperty().bind(viewModel.messageProperty());
    }

    private void bindLists() {
        bakeryListView.setItems(viewModel.getBakeryList());
        cakeListView.setItems(viewModel.getCakeList());
        stockListView.setItems(viewModel.getStockList());
        filterStockListView.setItems(viewModel.getStockList());
    }

    private void bindSelections() {
        bakeryListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> viewModel.selectedBakeryProperty().set(newValue)
        );

        cakeListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> viewModel.selectedCakeProperty().set(newValue)
        );

        stockListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> viewModel.selectedStockProperty().set(newValue)
        );
    }
    private void bindButtons() {
        addBakeryButton.setOnAction(event -> viewModel.getAddBakeryCommand().execute());
        updateBakeryButton.setOnAction(event -> viewModel.getUpdateBakeryCommand().execute());
        deleteBakeryButton.setOnAction(event -> viewModel.getDeleteBakeryCommand().execute());

        addCakeButton.setOnAction(event -> viewModel.getAddCakeCommand().execute());
        updateCakeButton.setOnAction(event -> viewModel.getUpdateCakeCommand().execute());
        deleteCakeButton.setOnAction(event -> viewModel.getDeleteCakeCommand().execute());

        searchCakeButton.setOnAction(event -> viewModel.getSearchCakeCommand().execute());
        filterAvailableButton.setOnAction(event -> viewModel.getFilterAvailableCommand().execute());
        filterValidButton.setOnAction(event -> viewModel.getFilterValidCommand().execute());
        showAllCakesButton.setOnAction(event -> viewModel.getShowAllCakesCommand().execute());
        refreshButton.setOnAction(event -> viewModel.getRefreshCommand().execute());
    }
}
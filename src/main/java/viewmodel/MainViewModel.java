package viewmodel;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;
import model.domain.Bakery;
import model.domain.Cake;
import model.domain.CakeStock;
import model.repository.*;
import viewmodel.commands.Command;
import viewmodel.commands.SimpleCommand;


import java.time.LocalDate;
import java.util.List;

public class MainViewModel {

    private final BakeryRepository bakeryRepository;
    private final CakeRepository cakeRepository;
    private final CakeStockRepository cakeStockRepository;

    private final StringProperty bakeryId = new SimpleStringProperty("");
    private final StringProperty bakeryName = new SimpleStringProperty("");
    private final StringProperty bakeryAddress = new SimpleStringProperty("");

    private final StringProperty cakeId = new SimpleStringProperty("");
    private final StringProperty cakeName = new SimpleStringProperty("");
    private final StringProperty cakePrice = new SimpleStringProperty("");
    private final StringProperty cakeImagePath = new SimpleStringProperty("");
    private final StringProperty displayedCakeImagePath = new SimpleStringProperty("");
    private final ObjectProperty<Image> displayedCakeImage = new SimpleObjectProperty<>();

    private final StringProperty stockId = new SimpleStringProperty("");
    private final StringProperty stockCakeId = new SimpleStringProperty("");
    private final StringProperty stockBakeryId = new SimpleStringProperty("");
    private final StringProperty stockQuantity = new SimpleStringProperty("");
    private final StringProperty stockExpiryDate = new SimpleStringProperty("");
    private final BooleanProperty stockAvailable = new SimpleBooleanProperty(false);

    private final StringProperty searchCakeName = new SimpleStringProperty("");
    private final StringProperty filterBakeryId = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");

    private final ObservableList<String> bakeryList = FXCollections.observableArrayList();
    private final ObservableList<String> cakeList = FXCollections.observableArrayList();
    private final ObservableList<String> stockList = FXCollections.observableArrayList();

    private final ObjectProperty<String> selectedBakery = new SimpleObjectProperty<>();
    private final ObjectProperty<String> selectedCake = new SimpleObjectProperty<>();
    private final ObjectProperty<String> selectedStock = new SimpleObjectProperty<>();

    private final Command addBakeryCommand;
    private final Command updateBakeryCommand;
    private final Command deleteBakeryCommand;

    private final Command addCakeCommand;
    private final Command updateCakeCommand;
    private final Command deleteCakeCommand;

    private final Command searchCakeCommand;
    private final Command filterAvailableCommand;
    private final Command filterValidCommand;
    private final Command showAllCakesCommand;
    private final Command refreshCommand;

    public MainViewModel() {
        this.bakeryRepository = new BakeryRepositoryImpl();
        this.cakeRepository = new CakeRepositoryImpl();
        this.cakeStockRepository = new CakeStockRepositoryImpl();

        this.addBakeryCommand = new SimpleCommand(this::addBakery);
        this.updateBakeryCommand = new SimpleCommand(this::updateBakery);
        this.deleteBakeryCommand = new SimpleCommand(this::deleteBakery);

        this.addCakeCommand = new SimpleCommand(this::addCake);
        this.updateCakeCommand = new SimpleCommand(this::updateCake);
        this.deleteCakeCommand = new SimpleCommand(this::deleteCake);

        this.searchCakeCommand = new SimpleCommand(this::searchCakeByName);
        this.filterAvailableCommand = new SimpleCommand(this::filterAvailableCakes);
        this.filterValidCommand = new SimpleCommand(this::filterValidCakes);
        this.showAllCakesCommand = new SimpleCommand(this::showAllCakes);
        this.refreshCommand = new SimpleCommand(this::refresh);

        selectedBakery.addListener((obs, oldValue, newValue) -> populateBakeryFields(newValue));
        selectedCake.addListener((obs, oldValue, newValue) -> populateCakeFields(newValue));
        selectedStock.addListener((obs, oldValue, newValue) -> populateStockFields(newValue));
        displayedCakeImagePath.addListener((obs, oldValue, newValue) -> updateDisplayedCakeImage(newValue));

        loadBakeries();
        loadCakes();
        loadStocks();
    }

    private void loadBakeries() {
        bakeryList.clear();
        List<Bakery> bakeries = bakeryRepository.findAll();
        for (Bakery bakery : bakeries) {
            bakeryList.add(formatBakery(bakery));
        }
    }

    private void loadCakes() {
        cakeList.clear();
        List<Cake> cakes = cakeRepository.findAll();
        for (Cake cake : cakes) {
            cakeList.add(formatCake(cake));
        }
    }

    private void loadStocks() {
        stockList.clear();
        List<CakeStock> stocks = cakeStockRepository.findAll();
        for (CakeStock stock : stocks) {
            stockList.add(formatStock(stock));
        }
    }

    private String formatBakery(Bakery bakery) {
        return bakery.getId() + " | " + bakery.getName() + " | " + bakery.getAddress();
    }

    private String formatCake(Cake cake) {
        return cake.getId() + " | " + cake.getName() + " | " + cake.getPrice() + " | " + cake.getImagePath();
    }

    private String formatStock(CakeStock stock) {
        return stock.getId() + " | " + stock.getCakeId() + " | " + stock.getBakeryId() + " | "
                + stock.getQuantity() + " | " + stock.getExpiryDate() + " | " + stock.isAvailable();
    }

    private void populateBakeryFields(String value) {
        if (value == null || value.isBlank()) {
            return;
        }

        String[] parts = value.split("\\s*\\|\\s*");
        if (parts.length < 3) {
            return;
        }

        bakeryId.set(parts[0]);
        bakeryName.set(parts[1]);
        bakeryAddress.set(parts[2]);
    }

    private void populateCakeFields(String value) {
        if (value == null || value.isBlank()) {
            return;
        }

        String[] parts = value.split("\\s*\\|\\s*");
        if (parts.length < 4) {
            return;
        }

        cakeId.set(parts[0]);
        cakeName.set(parts[1]);
        cakePrice.set(parts[2]);
        cakeImagePath.set(parts[3]);
        displayedCakeImagePath.set(parts[3]);
    }

    private void populateStockFields(String value) {
        if (value == null || value.isBlank()) {
            return;
        }

        String[] parts = value.split("\\s*\\|\\s*");
        if (parts.length < 6) {
            return;
        }

        stockId.set(parts[0]);
        stockCakeId.set(parts[1]);
        stockBakeryId.set(parts[2]);
        stockQuantity.set(parts[3]);
        stockExpiryDate.set(parts[4]);
        stockAvailable.set(Boolean.parseBoolean(parts[5]));
    }

    private void addBakery() {
        try {
            Bakery bakery = new Bakery();
            bakery.setName(bakeryName.get());
            bakery.setAddress(bakeryAddress.get());

            bakeryRepository.add(bakery);
            loadBakeries();
            message.set("Bakery added successfully.");
            clearBakeryFields();
        } catch (Exception e) {
            message.set("Error adding bakery: " + e.getMessage());
        }
    }

    private void updateBakery() {
        try {
            Bakery bakery = new Bakery();
            bakery.setId(Integer.parseInt(bakeryId.get()));
            bakery.setName(bakeryName.get());
            bakery.setAddress(bakeryAddress.get());

            bakeryRepository.update(bakery);
            loadBakeries();
            message.set("Bakery updated successfully.");
            clearBakeryFields();
        } catch (Exception e) {
            message.set("Error updating bakery: " + e.getMessage());
        }
    }

    private void deleteBakery() {
        try {
            int id = Integer.parseInt(bakeryId.get());
            bakeryRepository.delete(id);
            loadBakeries();
            message.set("Bakery deleted successfully.");
            clearBakeryFields();
        } catch (Exception e) {
            message.set("Error deleting bakery: " + e.getMessage());
        }
    }

    private void addCake() {
        try {
            Cake cake = new Cake();
            cake.setName(cakeName.get());
            cake.setPrice(Double.parseDouble(cakePrice.get()));
            cake.setImagePath(cakeImagePath.get());

            int generatedCakeId = cakeRepository.add(cake);

            CakeStock stock = new CakeStock();
            stock.setCakeId(generatedCakeId);
            stock.setBakeryId(Integer.parseInt(stockBakeryId.get()));
            stock.setQuantity(Integer.parseInt(stockQuantity.get()));
            stock.setExpiryDate(LocalDate.parse(stockExpiryDate.get()));
            stock.setAvailable(stockAvailable.get());

            cakeStockRepository.add(stock);

            loadCakes();
            loadStocks();
            message.set("Cake added successfully.");
            clearCakeFields();
            clearStockFields();
        } catch (Exception e) {
            message.set("Error adding cake: " + e.getMessage());
        }
    }

    private void updateCake() {
        try {
            Cake cake = new Cake();
            cake.setId(Integer.parseInt(cakeId.get()));
            cake.setName(cakeName.get());
            cake.setPrice(Double.parseDouble(cakePrice.get()));
            cake.setImagePath(cakeImagePath.get());

            cakeRepository.update(cake);
            loadCakes();
            message.set("Cake updated successfully.");
            clearCakeFields();
        } catch (Exception e) {
            message.set("Error updating cake: " + e.getMessage());
        }
    }

    private void deleteCake() {
        try {
            Cake cake = new Cake();
            cake.setId(Integer.parseInt(cakeId.get()));
            cakeRepository.delete(cake);
            loadCakes();
            message.set("Cake deleted successfully.");
            clearCakeFields();
        } catch (Exception e) {
            message.set("Error deleting cake: " + e.getMessage());
        }
    }

    private void searchCakeByName() {
        try {
            Cake cake = cakeRepository.findByName(searchCakeName.get());
            cakeList.clear();

            if (cake != null) {
                cakeList.add(formatCake(cake));

                cakeId.set(String.valueOf(cake.getId()));
                cakeName.set(cake.getName());
                cakePrice.set(String.valueOf(cake.getPrice()));
                cakeImagePath.set(cake.getImagePath());
                displayedCakeImagePath.set(cake.getImagePath());

                message.set("Cake found.");
            } else {
                clearCakeFields();
                message.set("Cake not found.");
            }
        } catch (Exception e) {
            message.set("Error searching cake: " + e.getMessage());
        }
    }
    private void filterAvailableCakes() {
        try {
            int bakeryIdValue = Integer.parseInt(filterBakeryId.get());
            List<CakeStock> stocks = cakeStockRepository.findAvailable(bakeryIdValue);

            stockList.clear();
            for (CakeStock stock : stocks) {
                stockList.add(formatStock(stock));
            }

            message.set("Available cakes loaded.");
        } catch (Exception e) {
            message.set("Error filtering available cakes: " + e.getMessage());
        }
    }

    private void filterValidCakes() {
        try {
            int bakeryIdValue = Integer.parseInt(filterBakeryId.get());
            List<CakeStock> stocks = cakeStockRepository.findByBakery(bakeryIdValue);

            stockList.clear();
            LocalDate today = LocalDate.now();

            for (CakeStock stock : stocks) {
                if (stock.getExpiryDate() != null && !stock.getExpiryDate().isBefore(today)) {
                    stockList.add(formatStock(stock));
                }
            }

            message.set("Valid cakes loaded.");
        } catch (Exception e) {
            message.set("Error filtering valid cakes: " + e.getMessage());
        }
    }

    private void showAllCakes() {
        try {
            cakeList.clear();
            List<Cake> cakes = cakeRepository.findAllSortedByName();
            for (Cake cake : cakes) {
                cakeList.add(formatCake(cake));
            }
            message.set("All cakes sorted by name loaded.");
        } catch (Exception e) {
            message.set("Error loading cakes: " + e.getMessage());
        }
    }

    private void refresh() {
        selectedBakery.set(null);
        selectedCake.set(null);
        selectedStock.set(null);

        clearBakeryFields();
        clearCakeFields();
        clearStockFields();

        searchCakeName.set("");
        filterBakeryId.set("");
        message.set("");

        loadBakeries();
        loadCakes();
        loadStocks();
    }

    private void clearBakeryFields() {
        bakeryId.set("");
        bakeryName.set("");
        bakeryAddress.set("");
    }

    private void clearCakeFields() {
        cakeId.set("");
        cakeName.set("");
        cakePrice.set("");
        cakeImagePath.set("");
        displayedCakeImagePath.set("");
        displayedCakeImage.set(null);
    }

    private void clearStockFields() {
        stockId.set("");
        stockCakeId.set("");
        stockBakeryId.set("");
        stockQuantity.set("");
        stockExpiryDate.set("");
        stockAvailable.set(false);
    }

    private void updateDisplayedCakeImage(String path) {
        try {
            if (path == null || path.isBlank()) {
                displayedCakeImage.set(null);
                return;
            }

            displayedCakeImage.set(new Image("file:" + path));
        } catch (Exception e) {
            displayedCakeImage.set(null);
        }
    }

    public StringProperty bakeryIdProperty() {
        return bakeryId;
    }

    public StringProperty bakeryNameProperty() {
        return bakeryName;
    }

    public StringProperty bakeryAddressProperty() {
        return bakeryAddress;
    }

    public StringProperty cakeIdProperty() {
        return cakeId;
    }

    public StringProperty cakeNameProperty() {
        return cakeName;
    }

    public StringProperty cakePriceProperty() {
        return cakePrice;
    }

    public StringProperty cakeImagePathProperty() {
        return cakeImagePath;
    }

    public StringProperty stockIdProperty() {
        return stockId;
    }

    public StringProperty stockCakeIdProperty() {
        return stockCakeId;
    }

    public StringProperty stockBakeryIdProperty() {
        return stockBakeryId;
    }

    public StringProperty stockQuantityProperty() {
        return stockQuantity;
    }

    public StringProperty stockExpiryDateProperty() {
        return stockExpiryDate;
    }

    public StringProperty displayedCakeImagePathProperty() {
        return displayedCakeImagePath;
    }

    public ObjectProperty<Image> displayedCakeImageProperty() {
        return displayedCakeImage;
    }

    public BooleanProperty stockAvailableProperty() {
        return stockAvailable;
    }

    public StringProperty searchCakeNameProperty() {
        return searchCakeName;
    }

    public StringProperty filterBakeryIdProperty() {
        return filterBakeryId;
    }

    public StringProperty messageProperty() {
        return message;
    }

    public ObservableList<String> getBakeryList() {
        return bakeryList;
    }

    public ObservableList<String> getCakeList() {
        return cakeList;
    }

    public ObservableList<String> getStockList() {
        return stockList;
    }

    public ObjectProperty<String> selectedBakeryProperty() {
        return selectedBakery;
    }

    public ObjectProperty<String> selectedCakeProperty() {
        return selectedCake;
    }

    public ObjectProperty<String> selectedStockProperty() {
        return selectedStock;
    }

    public Command getAddBakeryCommand() {
        return addBakeryCommand;
    }

    public Command getUpdateBakeryCommand() {
        return updateBakeryCommand;
    }

    public Command getDeleteBakeryCommand() {
        return deleteBakeryCommand;
    }

    public Command getAddCakeCommand() {
        return addCakeCommand;
    }

    public Command getUpdateCakeCommand() {
        return updateCakeCommand;
    }

    public Command getDeleteCakeCommand() {
        return deleteCakeCommand;
    }

    public Command getSearchCakeCommand() {
        return searchCakeCommand;
    }

    public Command getFilterAvailableCommand() {
        return filterAvailableCommand;
    }

    public Command getFilterValidCommand() {
        return filterValidCommand;
    }

    public Command getShowAllCakesCommand() {
        return showAllCakesCommand;
    }

    public Command getRefreshCommand() {
        return refreshCommand;
    }
}
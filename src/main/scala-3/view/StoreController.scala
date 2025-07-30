package view

import javafx.collections.FXCollections
import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.{TableView, TableColumn}
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.Scene
import javafx.stage.Stage
import model.StoreItem
import util.DatabaseManager

class StoreController {

  @FXML private var storeTable: TableView[StoreItem] = _
  @FXML private var nameColumn: TableColumn[StoreItem, String] = _
  @FXML private var priceColumn: TableColumn[StoreItem, Double] = _
  @FXML private var stockColumn: TableColumn[StoreItem, Int] = _
  @FXML private var descriptionColumn: TableColumn[StoreItem, String] = _

  @FXML def initialize(): Unit = {
    val items = FXCollections.observableArrayList(DatabaseManager.getAllStoreItems(): _*)

    nameColumn.setCellValueFactory(new PropertyValueFactory[StoreItem, String]("name"))
    priceColumn.setCellValueFactory(new PropertyValueFactory[StoreItem, Double]("price"))
    stockColumn.setCellValueFactory(new PropertyValueFactory[StoreItem, Int]("stock"))
    descriptionColumn.setCellValueFactory(new PropertyValueFactory[StoreItem, String]("description"))

    storeTable.setItems(items)
  }

  @FXML def goHome(): Unit = {
    val stage = storeTable.getScene.getWindow.asInstanceOf[Stage]
    val root = FXMLLoader.load(getClass.getResource("/view/HomePage.fxml"))
    stage.setScene(new Scene(root))
  }
}


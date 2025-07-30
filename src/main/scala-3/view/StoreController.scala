package view

import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.TableView
import model.StoreItem
import util.DatabaseManager

class StoreController {
  @FXML var storeTable: TableView[StoreItem] = _

  def initialize(): Unit = {
    val items = DatabaseManager.getAllStoreItems()
    storeTable.setItems(FXCollections.observableArrayList(items))
  }
}

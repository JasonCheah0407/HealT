package view

import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.{TableView, TextField}
import model.Ingredient
import util.DatabaseManager

class InventoryController {
  @FXML var ingredientTable: TableView[Ingredient] = _
  @FXML var nameField: TextField = _

  def initialize(): Unit = {
    // Load data from DB
    ingredientTable.setItems(FXCollections.observableArrayList(DatabaseManager.getAllIngredients()))
  }

  def handleAddIngredient(): Unit = {
    // Add logic and DB insert
  }
}

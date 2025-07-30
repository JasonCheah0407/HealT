package view

import javafx.collections.{FXCollections, ObservableList}
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.control.cell.PropertyValueFactory
import javafx.scene.input.MouseEvent
import javafx.scene.Scene
import javafx.stage.Stage
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import model.Ingredient
import util.DatabaseManager

class InventoryController {

  @FXML private var ingredientTable: TableView[Ingredient] = _
  @FXML private var idColumn: TableColumn[Ingredient, Int] = _
  @FXML private var nameColumn: TableColumn[Ingredient, String] = _
  @FXML private var quantityColumn: TableColumn[Ingredient, Double] = _
  @FXML private var unitColumn: TableColumn[Ingredient, String] = _
  @FXML private var expiryColumn: TableColumn[Ingredient, String] = _

  @FXML private var nameField: TextField = _
  @FXML private var quantityField: TextField = _
  @FXML private var unitField: TextField = _
  @FXML private var expiryField: TextField = _

  private var ingredientList: ObservableList[Ingredient] = _

  @FXML
  def initialize(): Unit = {
    // Set table column bindings
    idColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, Int]("id"))
    nameColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, String]("name"))
    quantityColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, Double]("quantity"))
    unitColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, String]("unit"))
    expiryColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, String]("expiryDate"))

    loadIngredients()
  }

  def loadIngredients(): Unit = {
    val ingredients = DatabaseManager.getAllIngredients()
    ingredientList = FXCollections.observableArrayList(ingredients: _*)
    ingredientTable.setItems(ingredientList)
  }

  @FXML
  def handleAddIngredient(event: ActionEvent): Unit = {
    try {
      val name = nameField.getText
      val quantity = quantityField.getText.toDouble
      val unit = unitField.getText
      val expiry = expiryField.getText

      if (name.nonEmpty && unit.nonEmpty && expiry.nonEmpty) {
        DatabaseManager.insertIngredient(name, quantity, unit, expiry)
        loadIngredients()
        clearFields()
      } else {
        showAlert("Please fill in all fields.")
      }
    } catch {
      case _: NumberFormatException =>
        showAlert("Invalid quantity format.")
      case ex: Exception =>
        showAlert("Error adding ingredient: " + ex.getMessage)
    }
  }

  @FXML
  def handleDeleteIngredient(event: ActionEvent): Unit = {
    val selected = ingredientTable.getSelectionModel.getSelectedItem
    if (selected != null) {
      DatabaseManager.deleteIngredient(selected.id)
      loadIngredients()
    } else {
      showAlert("Please select an ingredient to delete.")
    }
  }

  @FXML
  def goHome(event: ActionEvent): Unit = {
    val stage = ingredientTable.getScene.getWindow.asInstanceOf[Stage]
    val root = FXMLLoader.load(getClass.getResource("/view/HomePage.fxml"))
    stage.setScene(new Scene(root))
  }

  private def clearFields(): Unit = {
    nameField.clear()
    quantityField.clear()
    unitField.clear()
    expiryField.clear()
  }

  private def showAlert(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.WARNING)
    alert.setTitle("Warning")
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }
}

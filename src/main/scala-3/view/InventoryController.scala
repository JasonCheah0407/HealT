package view

import javafx.collections.{FXCollections, ObservableList}
import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.control.cell.PropertyValueFactory
import javafx.stage.Stage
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

  private val ingredientList: ObservableList[Ingredient] = FXCollections.observableArrayList()

  @FXML def initialize(): Unit = {
    idColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, Int]("id"))
    nameColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, String]("name"))
    quantityColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, Double]("quantity"))
    unitColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, String]("unit"))
    expiryColumn.setCellValueFactory(new PropertyValueFactory[Ingredient, String]("expiryDate"))

    ingredientTable.setItems(ingredientList)

    loadIngredientsFromDB()

    ingredientTable.getSelectionModel.selectedItemProperty().addListener { (_, _, selected) =>
      if (selected != null) {
        nameField.setText(selected.getName)
        quantityField.setText(selected.getQuantity.toString)
        unitField.setText(selected.getUnit)
        expiryField.setText(selected.getExpiryDate)
      }
    }

    ingredientTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY)
  }

  private def loadIngredientsFromDB(): Unit = {
    ingredientList.clear()
    val query = "SELECT * FROM ingredients"
    val stmt = DatabaseManager.getConnection().createStatement()
    val rs = stmt.executeQuery(query)

    while (rs.next()) {
      val ingredient = new Ingredient(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getDouble("quantity"),
        rs.getString("unit"),
        rs.getString("expiry_date")
      )
      ingredientList.add(ingredient)
    }

    rs.close()
    stmt.close()
  }

  @FXML def handleAddIngredient(): Unit = {
    try {
      val name = nameField.getText
      val quantity = quantityField.getText.toDouble
      val unit = unitField.getText
      val expiry = expiryField.getText

      val insertQuery = "INSERT INTO ingredients (name, quantity, unit, expiry_date) VALUES (?, ?, ?, ?)"
      val pstmt = DatabaseManager.getConnection().prepareStatement(insertQuery)
      pstmt.setString(1, name)
      pstmt.setDouble(2, quantity)
      pstmt.setString(3, unit)
      pstmt.setString(4, expiry)
      pstmt.executeUpdate()
      pstmt.close()

      loadIngredientsFromDB()

      nameField.clear()
      quantityField.clear()
      unitField.clear()
      expiryField.clear()
    } catch {
      case e: Exception => e.printStackTrace()
    }
  }

  @FXML def handleDeleteIngredient(): Unit = {
    val selected = ingredientTable.getSelectionModel.getSelectedItem
    if (selected != null) {
      val deleteQuery = "DELETE FROM ingredients WHERE id = ?"
      val pstmt = DatabaseManager.getConnection().prepareStatement(deleteQuery)
      pstmt.setInt(1, selected.getId)
      pstmt.executeUpdate()
      pstmt.close()

      ingredientList.remove(selected)
    }
  }

  @FXML def handleEditIngredient(): Unit = {
    val selected = ingredientTable.getSelectionModel.getSelectedItem
    if (selected != null) {
      try {
        val newName = nameField.getText
        val newQuantity = quantityField.getText.toDouble
        val newUnit = unitField.getText
        val newExpiry = expiryField.getText

        val updateQuery = "UPDATE ingredients SET name = ?, quantity = ?, unit = ?, expiry_date = ? WHERE id = ?"
        val pstmt = DatabaseManager.getConnection().prepareStatement(updateQuery)
        pstmt.setString(1, newName)
        pstmt.setDouble(2, newQuantity)
        pstmt.setString(3, newUnit)
        pstmt.setString(4, newExpiry)
        pstmt.setInt(5, selected.getId)
        pstmt.executeUpdate()
        pstmt.close()

        loadIngredientsFromDB()

        nameField.clear()
        quantityField.clear()
        unitField.clear()
        expiryField.clear()
      } catch {
        case e: Exception => e.printStackTrace()
      }
    }
  }

  @FXML def goHome(): Unit = {
    val stage = ingredientTable.getScene.getWindow.asInstanceOf[Stage]
    val loader = new javafx.fxml.FXMLLoader(getClass.getResource("/view/HomePage.fxml"))
    val root = loader.load[javafx.scene.Parent]()
    stage.setScene(new javafx.scene.Scene(root))
    stage.setTitle("Home Page")
  }
}

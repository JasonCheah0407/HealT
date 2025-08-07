package view

import javafx.application.Platform
import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.{Button, Label, ListCell, ListView, SplitPane, TableColumn, TableView, TextField}
import javafx.scene.control.cell.PropertyValueFactory
import javafx.collections.{FXCollections, ObservableList}
import javafx.scene.Scene
import javafx.stage.Stage
import model.{FoodItemDisplay, NutrientDisplay}
import util.DatabaseManager
import javafx.collections.FXCollections
import javafx.collections.ObservableList

import java.sql.{Connection, DriverManager, ResultSet}
import scala.collection.mutable.ListBuffer


class NutritionController {
  @FXML private var searchField: TextField = _
  @FXML private var foodListView: ListView[FoodItemDisplay] = _
  @FXML private var descriptionColumn: TableColumn[FoodItemDisplay, String] = _
  @FXML private var brandColumn: TableColumn[FoodItemDisplay, String] = _
  @FXML private var categoryColumn: TableColumn[FoodItemDisplay, String] = _

  @FXML private var nutrientTable: TableView[NutrientDisplay] = _
  @FXML private var nutrientNameColumn: TableColumn[NutrientDisplay, String] = _
  @FXML private var nutrientValueColumn: TableColumn[NutrientDisplay, java.lang.Double] = _
  @FXML private var nutrientUnitColumn: TableColumn[NutrientDisplay, String] = _
  
  @FXML private var splitPane: SplitPane = _
  
  private val conn = DatabaseManager.getConnection()

  @FXML
  def initialize(): Unit = {

    // Delay setting divider until layout is shown
    Platform.runLater(() => {
      splitPane.setDividerPositions(0.32) // Adjust to your desired position
    })
    
    nutrientNameColumn.setCellValueFactory(new PropertyValueFactory("name"))
    nutrientValueColumn.setCellValueFactory(new PropertyValueFactory("value"))
    nutrientUnitColumn.setCellValueFactory(new PropertyValueFactory("unit"))

    foodListView.setCellFactory(_ => new ListCell[FoodItemDisplay]() {
      override def updateItem(item: FoodItemDisplay, empty: Boolean): Unit = {
        super.updateItem(item, empty)
        if (empty || item == null) {
          setText(null)
        } else {
          val brand = item.brand.trim
          if (brand.nonEmpty)
            setText(s"${item.description} ($brand)")
          else
            setText(item.description)
        }
      }
    })
    
    foodListView.getSelectionModel.selectedItemProperty().addListener((_, _, selectedItem) => {
      if (selectedItem != null) showNutrition(selectedItem.id)
    })
  }

  @FXML
  def onSearchClicked(): Unit = {
    val keyword = searchField.getText.trim.toLowerCase
    if (keyword.nonEmpty) {
      val stmt = conn.prepareStatement(
        "SELECT id, description, brand_name, food_category FROM food_items WHERE LOWER(description) LIKE ?"
      )
      stmt.setString(1, s"%$keyword%")
      val rs = stmt.executeQuery()

      val results = scala.collection.mutable.ListBuffer[FoodItemDisplay]()

      while (rs.next()) {
        val id = rs.getInt("id")
        val desc = rs.getString("description")
        val brand = Option(rs.getString("brand_name")).getOrElse("")
        val category = Option(rs.getString("food_category")).getOrElse("")
        results += new FoodItemDisplay(id, desc, brand, category)
      }

      rs.close()
      stmt.close()

      val observableResults: ObservableList[FoodItemDisplay] =
        FXCollections.observableArrayList(results.toSeq: _*)

      foodListView.setItems(observableResults)
    }
  }


  def showNutrition(foodId: Int): Unit = {
    val stmt = conn.prepareStatement("SELECT name, value, unit FROM nutrients WHERE food_id = ?")
    stmt.setInt(1, foodId)
    val rs = stmt.executeQuery()

    val nutrients = scala.collection.mutable.ListBuffer[NutrientDisplay]()

    while (rs.next()) {
      val name = rs.getString("name")
      val value = rs.getDouble("value")
      val unit = rs.getString("unit")
      nutrients += new NutrientDisplay(name, value, unit)
    }

    rs.close()
    stmt.close()

    val observableNutrients: ObservableList[NutrientDisplay] =
      FXCollections.observableArrayList(nutrients.toSeq: _*)

    nutrientTable.setItems(observableNutrients)
  }


  @FXML
  def onHomeClicked(): Unit = {
    val stage = foodListView.getScene.getWindow.asInstanceOf[Stage]
    val loader = new FXMLLoader(getClass.getResource("/view/HomePage.fxml"))
    val root = loader.load[javafx.scene.Parent]()
    stage.setScene(new Scene(root))
    stage.setTitle("Home Page")
  }
  
}


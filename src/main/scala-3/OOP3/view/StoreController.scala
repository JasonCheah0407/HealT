package OOP3.view

import OOP3.model.StoreItem
import OOP3.util.DatabaseManager
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.stage.Stage
import javafx.scene.Scene
import javafx.geometry.Insets


class StoreController {

  @FXML private var searchField: TextField = _
  @FXML private var productListVBox: VBox = _
  @FXML private var cartListView: ListView[String] = _
  @FXML private var totalLabel: Label = _

  private var cartItems: List[StoreItem] = List()
  private var allItems: List[StoreItem] = List()

  @FXML
  def initialize(): Unit = {
    allItems = DatabaseManager.getAllStoreItems()
    showItems(allItems)
  }

  @FXML
  def onSearchClicked(): Unit = {
    val query = searchField.getText.trim.toLowerCase
    val filtered = allItems.filter(item => item.name.toLowerCase.contains(query))
    showItems(filtered)
  }

  private def showItems(items: List[StoreItem]): Unit = {
    productListVBox.getChildren.clear()

    for (item <- items) {
      val nameLabel = new Label(item.name)
      val priceLabel = new Label(f"RM ${item.price}%.2f")
      val addButton = new Button("Add to Cart")

      addButton.setOnAction(_ => addToCart(item))

      val itemBox = new VBox(5, nameLabel, priceLabel, addButton)
      itemBox.setPadding(new Insets(10))
      itemBox.setStyle("-fx-border-color: #ccc; -fx-background-color: #f9f9f9;")

      productListVBox.getChildren.add(itemBox)
    }
  }

  private def addToCart(item: StoreItem): Unit = {
    cartItems :+= item
    cartListView.getItems.add(s"${item.name} - RM ${item.price}%.2f")
    updateTotal()
  }

  private def updateTotal(): Unit = {
    val total = cartItems.map(_.price).sum
    totalLabel.setText(f"Total: RM ${total}%.2f")
  }

  @FXML
  def onCheckoutClicked(): Unit = {
    if (cartItems.nonEmpty) {
      cartItems = List()
      cartListView.getItems.clear()
      updateTotal()
      showConfirmation("Thank you for your purchase!")
    } else {
      showConfirmation("Your cart is empty.")
    }
  }

  private def showConfirmation(message: String): Unit = {
    val alert = new Alert(Alert.AlertType.INFORMATION)
    alert.setTitle("Checkout")
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }

  @FXML
  def onHomeClicked(): Unit = {
    val stage = searchField.getScene.getWindow.asInstanceOf[Stage]
    val root = FXMLLoader.load(getClass.getResource("Home.fxml"))
    stage.setScene(new Scene(root))
  }
}

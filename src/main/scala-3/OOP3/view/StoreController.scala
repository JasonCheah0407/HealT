package OOP3.view

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.layout.TilePane
import javafx.scene.control.Alert.AlertType
import OOP3.util.DatabaseManager
import OOP3.model.StoreItem
import javafx.scene.control.ListView
import javafx.scene.Node
import javafx.scene.text.Text
import javafx.scene.layout.VBox
import javafx.event.ActionEvent

import scala.collection.mutable.ListBuffer

class StoreController {

  @FXML private var searchField: TextField = _
  @FXML private var productTilePane: TilePane = _
  @FXML private var cartListView: ListView[String] = _
  @FXML private var totalLabel: Label = _

  private val cartItems = ListBuffer[StoreItem]()

  @FXML
  def initialize(): Unit = {
    loadProducts(DatabaseManager.getAllStoreItems())
  }

  private def loadProducts(products: List[StoreItem]): Unit = {
    productTilePane.getChildren.clear()
    for (item <- products) {
      val productBox = new VBox(5)
      productBox.getChildren.addAll(
        new Label(item.name),
        new Label(f"$$${item.price}%.2f"),
        createAddToCartButton(item)
      )
      productTilePane.getChildren.add(productBox)
    }
  }

  private def createAddToCartButton(item: StoreItem): Button = {
    val button = new Button("Add to Cart")
    button.setOnAction(_ => {
      cartItems += item
      cartListView.getItems.setAll(cartItems.map(_.name).toSeq: _*)
      updateTotal()
    })
    button
  }


  @FXML
  def onSearchClicked(): Unit = {
    val query = searchField.getText.toLowerCase
    val filtered = DatabaseManager.getAllStoreItems()
      .filter(_.name.toLowerCase.contains(query))
    loadProducts(filtered)
  }

  @FXML
  def handleHome(): Unit = {
    // Reload all products
    loadProducts(DatabaseManager.getAllStoreItems())
    searchField.clear()
  }

  @FXML
  def onCheckoutClicked(): Unit = {
    if (cartItems.nonEmpty) {
      val alert = new Alert(AlertType.INFORMATION)
      alert.setTitle("Checkout")
      alert.setHeaderText(null)
      alert.setContentText("Checkout Successful!")
      alert.showAndWait()

      cartItems.clear()
      cartListView.getItems.clear()
      updateTotal()
    } else {
      val alert = new Alert(AlertType.WARNING)
      alert.setTitle("Checkout")
      alert.setHeaderText(null)
      alert.setContentText("Your cart is empty!")
      alert.showAndWait()
    }
  }

  private def updateTotal(): Unit = {
    val total = cartItems.map(_.price).sum
    totalLabel.setText(f"Total: $$${total}%.2f")
  }
}

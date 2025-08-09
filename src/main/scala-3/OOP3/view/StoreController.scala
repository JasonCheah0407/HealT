package OOP3.view

import OOP3.MainApp
import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.*
import javafx.scene.layout.TilePane
import javafx.scene.control.Alert.AlertType
import OOP3.util.DatabaseManager
import OOP3.model.StoreItem
import javafx.event.ActionEvent
import javafx.scene.Node
import javafx.scene.media.AudioClip

import scala.collection.mutable.ListBuffer

class StoreController {

  val clickSound: AudioClip = new AudioClip(getClass.getResource("/audio/click.mp3").toString)


  @FXML private var searchField: TextField = _
  @FXML private var productTilePane: TilePane = _
  @FXML private var cartListView: ListView[String] = _
  @FXML private var totalLabel: Label = _

  // Cart holds StoreItem objects
  private val cartItems = ListBuffer.empty[StoreItem]

  @FXML
  def initialize(): Unit = {
    val all = DatabaseManager.getAllStoreItems()
    loadProducts(all)
  }

  private def loadProducts(items: Seq[StoreItem]): Unit = {
    productTilePane.getChildren.clear()

    for (item <- items) {
      val loader = new FXMLLoader(getClass.getResource("/view/StoreItemCard.fxml"))
      val cardNode = loader.load().asInstanceOf[Node]
      val controller = loader.getController[StoreItemCardController]
      controller.setData(item)
      controller.setParentController(this)       // Pass parent controller here
      productTilePane.getChildren.add(cardNode)
    }
  }

  def addItemToCart(item: StoreItem): Unit = {
    cartItems += item
    cartListView.getItems.add(item.name + f" - RM${item.price}%.2f")
    updateTotal()
  }

  @FXML
  def onSearchClicked(event: ActionEvent): Unit = {
    clickSound.play()
    val query = Option(searchField.getText).getOrElse("").trim.toLowerCase
    val filtered = DatabaseManager.getAllStoreItems()
      .filter(_.name.toLowerCase.contains(query))
    loadProducts(filtered)
  }

  @FXML
  def handleHome(): Unit = {
    clickSound.play()
    MainApp.showHomePage()
  }

  @FXML
  def onCheckoutClicked(): Unit = {
    clickSound.play()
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
    totalLabel.setText(f"Total: RM${total}%.2f")
  }

  @FXML
  def onRemoveSelectedClicked(): Unit = {
    clickSound.play()
    val selectedIndex = cartListView.getSelectionModel.getSelectedIndex
    if (selectedIndex >= 0 && selectedIndex < cartItems.size) {
      cartItems.remove(selectedIndex)
      cartListView.getItems.remove(selectedIndex)
      updateTotal()
    } else {
      val alert = new Alert(AlertType.WARNING)
      alert.setTitle("Remove Item")
      alert.setHeaderText(null)
      alert.setContentText("Please select an item to remove.")
      alert.showAndWait()
    }
  }

  @FXML
  def onClearCartClicked(): Unit = {
    clickSound.play()
    if (cartItems.nonEmpty) {
      cartItems.clear()
      cartListView.getItems.clear()
      updateTotal()
    } else {
      val alert = new Alert(AlertType.INFORMATION)
      alert.setTitle("Clear Cart")
      alert.setHeaderText(null)
      alert.setContentText("Your cart is already empty.")
      alert.showAndWait()
    }
  }

  @FXML
  def onClearSearchClicked(): Unit = {
    clickSound.play()
    searchField.clear()
    loadProducts(DatabaseManager.getAllStoreItems())
  }

}

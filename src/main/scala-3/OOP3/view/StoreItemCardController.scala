package OOP3.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label}
import javafx.scene.image.{Image, ImageView}
import OOP3.model.StoreItem
import javafx.scene.media.AudioClip

class StoreItemCardController {

  val clickSound: AudioClip = new AudioClip(getClass.getResource("/audio/click.mp3").toString)

  @FXML private var productImage: ImageView = _
  @FXML private var productName: Label = _
  @FXML private var productPrice: Label = _
  @FXML private var addToCartButton: Button = _

  private var storeItem: StoreItem = _

  // Parent controller reference - setter will be called after FXMLLoader load()
  private var parentController: StoreController = _

  def setData(item: StoreItem): Unit = {
    storeItem = item
    productName.setText(item.name)
    productPrice.setText(f"RM${item.price}%.2f")
    if (item.imagePath != null && item.imagePath.nonEmpty) {
      productImage.setImage(new Image(item.imagePath))
    }
  }

  def setParentController(controller: StoreController): Unit = {
    this.parentController = controller
  }

  @FXML
  private def handleAddToCart(): Unit = {
    clickSound.play()
    if (parentController != null) {
      parentController.addItemToCart(storeItem)
    }
  }
}

package OOP3

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import scalafx.scene
import scalafx.scene.image.Image


object MainApp extends JFXApp3 {

  var rootPane: Option[javafx.scene.layout.BorderPane] = None

  override def start(): Unit = {
    val loader = new FXMLLoader(getClass.getResource("/view/RootLayout.fxml"))
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Some(rootLayout)

    val mainScene = new Scene(rootLayout)
    stage = new PrimaryStage() {
      title = "Heal-T"
      width = 1000
      height = 700
      resizable = false
      scene = mainScene
      icons += new Image(getClass.getResourceAsStream("/image/app_icon.jpg"))
    }


    mainScene.stylesheets.add(getClass.getResource("/css/HomePage.css").toExternalForm)
    mainScene.stylesheets.add(getClass.getResource("/css/table-style.css").toExternalForm)
    mainScene.stylesheets.add(getClass.getResource("/css/form-field.css").toExternalForm)
    mainScene.stylesheets.add(getClass.getResource("/css/store.css").toExternalForm)

    showHomePage() // Start on home page
  }

  def showHomePage(): Unit = {
    setCenter("/view/HomePage.fxml")
  }

  def showInventoryPage(): Unit = {
    setCenter("/view/inventory.fxml")
  }

  def showNutritionPage(): Unit = {
    setCenter("/view/Nutrition.fxml")
  }

  def showStorePage(): Unit = {
    setCenter("/view/Store.fxml")
  }

  private def setCenter(resourcePath: String): Unit = {
    val loader = new FXMLLoader(getClass.getResource(resourcePath))
    val page = loader.load[javafx.scene.Parent]() // works with VBox, BorderPane, AnchorPane, etc.
    rootPane.foreach(_.setCenter(page))

  }

}

package OOP3.model

import javafx.beans.property.*

class Ingredient(_id: Int, _name: String, _quantity: Double, _unit: String, _expiryDate: String) {

  val id: IntegerProperty = new SimpleIntegerProperty(_id)
  val name: StringProperty = new SimpleStringProperty(_name)
  val quantity: DoubleProperty = new SimpleDoubleProperty(_quantity)
  val unit: StringProperty = new SimpleStringProperty(_unit)
  val expiryDate: StringProperty = new SimpleStringProperty(_expiryDate)

  // Getters
  def getId: Int = id.get()
  def getName: String = name.get()
  def getQuantity: Double = quantity.get()
  def getUnit: String = unit.get()
  def getExpiryDate: String = expiryDate.get()

  // Setters
  def setId(value: Int): Unit = id.set(value)
  def setName(value: String): Unit = name.set(value)
  def setQuantity(value: Double): Unit = quantity.set(value)
  def setUnit(value: String): Unit = unit.set(value)
  def setExpiryDate(value: String): Unit = expiryDate.set(value)

  // Properties (for TableView bindings)
  def idProperty: IntegerProperty = id
  def nameProperty: StringProperty = name
  def quantityProperty: DoubleProperty = quantity
  def unitProperty: StringProperty = unit
  def expiryDateProperty: StringProperty = expiryDate
}

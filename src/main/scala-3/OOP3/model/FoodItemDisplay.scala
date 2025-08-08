package OOP3.model

class FoodItemDisplay(val id: Int, val description: String, val brand: String, val category: String) {
  override def toString: String = s"$description ($brand)"
}


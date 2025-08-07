package util

import model.NutritionInfo

object ApiService {
  def fetchNutrition(query: String): NutritionInfo = {
    // Replace with actual API call logic
    // Example return for testing
    NutritionInfo(
      calories = 95.0,
      protein = 0.5,
      fat = 0.3,
      carbs = 25.0
    )
  }
}

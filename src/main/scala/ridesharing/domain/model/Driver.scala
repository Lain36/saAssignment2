

enum Availability:
  case Available
  case Reserved
  case OnRide


case class Driver(name: String, id : Int, var location : Location, var availability : Availability = Availability.Available )
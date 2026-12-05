

enum Availability:
  case Available
  case Reserved
  case OnRide


case class Driver(name: String, id : Int, location : Location, availability : Availability = Availability.Available )
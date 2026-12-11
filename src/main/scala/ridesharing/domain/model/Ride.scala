

// trait RideRequestReturn 

// case class RideRejected(reason : String) extends RideRequestReturn
// case class DriverAssigned(driverInfo : String) extends RideRequestReturn
// case class RideComplited(rideInfo : String) extends RideRequestReturn



// class RideBuilder() :
//     private var passenger : Passenger
//     private var driver : Driver
//     private var price : Float
//     private var pickup : Location
//     private var dropOff : Location


enum RideState:
  case DriverReserved
  case WaitingConfirmation
  case InProgress
  case Complited 
  case Cancelled
  

case class Ride(id: Int, passenger : Passenger, driver : Driver, pickup : Location, dropOff : Location , state:  RideState, fare : Float)
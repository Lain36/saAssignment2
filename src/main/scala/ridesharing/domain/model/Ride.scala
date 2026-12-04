
trait RequestReturn 

case class RideRejected(reason : String) extends RequestReturn
case class DriverAssigned(driverInfo : String) extends RequestReturn
case class RideComplited(rideInfo : String) extends RequestReturn


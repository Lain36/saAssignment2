import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext
import scala.collection.mutable




class DriverManager(quadDrivers : QuadDrivers) :
    val drivers : mutable.Map[Int, RegisteredDriver] = mutable.Map.empty[Int, RegisteredDriver] 
    

    

    def reserveClosestDriver(location : Location, rejectedDrivers: Set[Int]) : Option[RegisteredDriver] = 
        quadDrivers.findDriver(location, getAvailableDrivers(), rejectedDrivers) match 
            case Some(id) =>
                updateDriverAvailability(id, Availability.Reserved)
                getRegisteredDriver(id)
            case None =>
                None 
                    

        

    def updateDriverAvailability(driverId  : Int, availabilityState : Availability) : Unit =
        getRegisteredDriver(driverId) match
            case None => 
                // new throw IllegalStateException(s"drivers doesn't contains driver with id : ${driverId} ")
                None
            case Some(registeredDriver) =>
                registeredDriver.driver.availability = availabilityState
        



    def getAvailableDrivers() : Set[Int] = 

        drivers.iterator.collect{
            case (id, registeredDriver)  
                if registeredDriver.driver.availability == Availability.Available => id
        }.toSet
        
        



    def addDriver(registeredDriver : RegisteredDriver) : Unit = 
        //create RegisteredDriver
        
        drivers.get(registeredDriver.driver.id) match 
            case Some(driver) =>
                println("driver already present in map")
            case _ =>
                drivers.addOne(registeredDriver.driver.id -> registeredDriver)
                quadDrivers.insert(registeredDriver.driver.id, registeredDriver.driver.location)


    // def findClosestDriver(pickup : Location ) : Option[RegisteredDriver] = 
    //     quadDrivers.findDriver(pickup) match 
    //         case Some(id) =>
    //             drivers.get(id)

    //         case _ =>
    //             println("no driver found")
    //             Option.empty

    def getRegisteredDriver(driverId : Int) : Option[RegisteredDriver] = 
        return drivers.get(driverId)
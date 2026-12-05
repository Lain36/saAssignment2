import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext
import scala.collection.mutable




class DriverManager(quadDrivers : QuadDrivers) :
    val drivers : mutable.Map[Int, Driver] = mutable.Map.empty[Int, Driver] 

    



    def addDriver(driver : Driver) : Unit = 
        
        drivers.get(driver.id) match 
            case Some(driver) =>
                println("driver already present in map")
            case _ =>
                drivers.addOne(driver.id -> driver)
                quadDrivers.insert(driver.id, driver.location)


    def findClosestDriver(pickup : Location ) : Option[Driver] = 
        var driverID = quadDrivers.findDriver(pickup) 
        driverID match 
            case Some(id) =>
                drivers.get(id)
            case _ =>
                println("no driver found")
                Option.empty
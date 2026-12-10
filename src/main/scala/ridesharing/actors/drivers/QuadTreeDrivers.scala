
import scala.collection.mutable

final case class QuadBounds( topLeft: Location,bothRight: Location):
    require(topLeft.x < bothRight.x && topLeft.y < bothRight.y, "Invalid QuadTree boundaries")

    def contains(point: Location): Boolean =
        point.x >= topLeft.x && point.x <= bothRight.x &&
        point.y >= topLeft.y && point.y <= bothRight.y

    // Minimum squared Euclidean distance from a point to this rectangle.
    // Used to avoid exploring quadrants that cannot contain a closer driver.
    def minDistanceSquared(point: Location): Double =
        val dx = if point.x < topLeft.x then topLeft.x - point.x 
        else if point.x > bothRight.x then point.x - bothRight.x else 0.0

        val dy = if point.y < topLeft.y then topLeft.y - point.y
                else if point.y > bothRight.y then point.y - bothRight.y else 0.0

        dx * dx + dy * dy


object QuadDrivers:

    private case class DriverIndex( driverId: Int, location: Location )

    private enum QuadrantIndex:
        case NorthWest
        case NorthEast
        case SouthWest
        case SouthEast

    def apply( bounds: QuadBounds, capacity: Int = 2, depth: Int = 0, maxDepth: Int = 20 ): QuadDrivers =
        require(capacity > 0)
        require(maxDepth >= 0)

        new QuadDrivers(bounds, capacity, depth, maxDepth)


class QuadDrivers( val bounds: QuadBounds, capacity: Int, depth: Int,maxDepth: Int ):

    import QuadDrivers.*

    private var children: Option[mutable.Map[QuadrantIndex, QuadDrivers]] = None

    private var leafFlag: Boolean = true

    private var drivers: Vector[DriverIndex] = Vector.empty


    // --------------------------------------------------
    // INSERT
    // --------------------------------------------------

    def insert(driverId : Int , location : Location): Boolean =
        val entry = DriverIndex(driverId, location)
        insert(entry)

    private def insert(entry : DriverIndex) : Boolean = 

         

        val location : Location = entry.location

        if !bounds.contains(location) then
            false

        else if leafFlag then
            if drivers.size < capacity || depth >= maxDepth then
                drivers = drivers :+ entry
                true

            else
            // Leaf is full: subdivide it.
                subdivide()

                // Save existing drivers and empty the current leaf.
                val previousDrivers = drivers
                drivers = Vector.empty

                // Redistribute the existing drivers.
                previousDrivers.foreach { existingDriver =>
                    if !insertIntoChild(existingDriver) then
                        throw new IllegalStateException("Could not redistribute an existing driver")
                    }

                // Insert the new driver.
                insertIntoChild(entry)

        else
            // Internal node: continue recursively.
            insertIntoChild(entry)


    private def insertIntoChild(entry: DriverIndex): Boolean =

        val index = determineQuadrantIndex(entry.location)

        children match
            case Some(nodes) =>
                nodes.get(index) match
                    case Some(child) =>
                        child.insert(entry)
                    case None =>
                        throw new IllegalStateException( "Missing quadrant in QuadTree" )
            case None =>
                throw new IllegalStateException("Node has not been subdivided")


    // --------------------------------------------------
    // SUBDIVIDE
    // --------------------------------------------------

    private def subdivide(): Unit =

        val midX = (bounds.topLeft.x + bounds.bothRight.x) / 2
        val midY = (bounds.topLeft.y + bounds.bothRight.y) / 2

        val minX = bounds.topLeft.x
        val minY = bounds.topLeft.y

        val maxX = bounds.bothRight.x
        val maxY = bounds.bothRight.y

        val nodes = mutable.Map[QuadrantIndex, QuadDrivers]()

        // North-West
        nodes.addOne(
            QuadrantIndex.NorthWest -> QuadDrivers( QuadBounds( Location(minX, minY), Location(midX, midY) ),
                capacity, depth + 1, maxDepth)
        )

        // North-East
        nodes.addOne(
            QuadrantIndex.NorthEast ->QuadDrivers(QuadBounds( Location(midX, minY), Location(maxX, midY)),
                capacity,depth + 1,maxDepth)
        )

        // South-West
        nodes.addOne( 
            QuadrantIndex.SouthWest ->QuadDrivers(QuadBounds(Location(minX, midY), Location(midX, maxY)),
                capacity,depth + 1, maxDepth )
        )

        // South-East
        nodes.addOne(
            QuadrantIndex.SouthEast ->QuadDrivers(QuadBounds( Location(midX, midY), Location(maxX, maxY)),
                capacity, depth + 1,maxDepth)
        )

        children = Some(nodes)
        leafFlag = false


    // --------------------------------------------------
    // DETERMINE QUADRANT
    // --------------------------------------------------

    private def determineQuadrantIndex(location: Location): QuadrantIndex =

        val midX = (bounds.topLeft.x + bounds.bothRight.x) / 2
        val midY = (bounds.topLeft.y + bounds.bothRight.y) / 2

        if location.x <= midX then
            if location.y <= midY then
                QuadrantIndex.NorthWest
            else
                QuadrantIndex.SouthWest
        else
            if location.y <= midY then
                QuadrantIndex.NorthEast
            else
                QuadrantIndex.SouthEast


    // --------------------------------------------------
    // FIND CLOSEST DRIVER
    // --------------------------------------------------

    

    def findDriver( pickup: Location, availableDrivers : Set[Int], rejectedDrivers : Set[Int] ): Option[Int] =

        var bestDriver: Option[DriverIndex] = None

        def distanceSquared( first: Location,second: Location): Double =
            val dx = first.x - second.x
            val dy = first.y - second.y
            dx * dx + dy * dy


        def considerDriver(candidate: DriverIndex): Unit =

        if availableDrivers.contains(candidate.driverId) && !rejectedDrivers.contains(candidate.driverId) then

            bestDriver match

                case None =>
                    bestDriver = Some(candidate)

                case Some(currentBest) =>
                    val candidateDistance = distanceSquared(candidate.location, pickup)
                    val bestDistance = distanceSquared(currentBest.location, pickup)

                    if candidateDistance < bestDistance || (candidateDistance == bestDistance && candidate.driverId < currentBest.driverId) then
                        bestDriver = Some(candidate)


        def search(node: QuadDrivers): Unit =

            val minPossibleDistance = node.bounds.minDistanceSquared(pickup)

            // Only explore this node if it could contain
            // a driver closer than (or equally close to) our best candidate.
            val shouldExplore = bestDriver match
                case None =>
                    true

                case Some(currentBest) =>
                    minPossibleDistance <= distanceSquared(currentBest.location, pickup)


            if shouldExplore then
                if node.leafFlag then
                    node.drivers.foreach(considerDriver)
                else
                    node.children match
                        case Some(nodes) =>
                            // Explore the closest geographical regions first.
                            nodes.values.toSeq.sortBy(_.bounds.minDistanceSquared(pickup)).foreach(search)

                        case None =>
                            throw new IllegalStateException("Internal node has no children")

        search(this)
        bestDriver.map(_.driverId)


    // --------------------------------------------------
    // REMOVE DRIVER
    // --------------------------------------------------

    def removeDriver(driverId: Int): Boolean =

        if leafFlag then
            val previousSize = drivers.size
            drivers = drivers.filterNot(_.driverId == driverId)
            drivers.size < previousSize

        else

            children match
                case Some(nodes) =>
                    // Search recursively until the driver is found.
                    nodes.valuesIterator.map(_.removeDriver(driverId)).exists(identity)
                case None =>
                    false


    // --------------------------------------------------
    // UPDATE DRIVER LOCATION
    // --------------------------------------------------

    def updateLocation( driverId: Int, newLocation: Location): Boolean =
        // Don't remove the old entry if the new location
        // is outside the root's boundaries.
        if !bounds.contains(newLocation) then
            false
        else if removeDriver(driverId) then
            insert( DriverIndex(driverId, newLocation))
        else
            false

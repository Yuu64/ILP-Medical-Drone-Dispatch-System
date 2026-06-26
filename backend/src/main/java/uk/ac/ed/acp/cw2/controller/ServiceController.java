package uk.ac.ed.acp.cw2.controller;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestTemplate;


import uk.ac.ed.acp.cw2.model.*;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;
import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Controller class that handles various HTTP endpoints for the application.
 * Provides functionality for serving the index page, retrieving a static UUID,
 * and managing key-value pairs through POST requests.
 */
@CrossOrigin(origins = "*")
@RestController()
@RequestMapping("/api/v1")
public class ServiceController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceController.class);
    private final String ilpEndpoint;

    @Autowired
    public ServiceController(String ilpEndpoint) {
        this.ilpEndpoint = ilpEndpoint;
    }

    //@Value("${ilp.service.url}")
    public URL serviceUrl;


    @GetMapping("/")
    public String index() {
        return "<html><body>" +
                "<h1>Welcome from ILP</h1>" +
                "<h4>ILP-REST-Service-URL:</h4> <a href=\"" + serviceUrl + "\" target=\"_blank\"> " + serviceUrl+ " </a>" +
                "</body></html>";
    }

    /**
     * handles GET request through api/v1/uid
     * returns my uid
     */
    @GetMapping("/uid")
    public String uid() {
        return "s2475254";
    }

    /**
     * handles POST request to api/v1/distanceTo
     * reads in json file with 2 positions
     * returns euclidean distance of the 2 points (if valid)
     */
    @PostMapping("/distanceTo")
    public double distanceTo(@RequestBody DistanceTo distanceTo) {

        //checks whether either positions were valid or missing. if invalid, returns bad request on 400 level
        if (distanceTo.getPosition1()==null || distanceTo.getPosition2()==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        Position p1 = distanceTo.getPosition1();
        Position p2 = distanceTo.getPosition2();

        //checks for invalidity on all given latitudes or longitudes
        if (p1.getLng() == null || p1.getLat() == null || p2.getLng() == null || p2.getLat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        //extracts coordinate values for calculation
        double lng1 = p1.getLng();
        double lat1 = p1.getLat();
        double lng2 = p2.getLng();
        double lat2 = p2.getLat();

        if (!(lng1 >= -4 && lng1 <= -2 && lat1 >= 55 && lat1 <= 57 && lng2 >= -4 && lng2 <= -2 && lat2 >= 55 && lat2 <= 57)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinates");
        }

        //calculates dist, the euclidean distance of position1 and position2
        double dist = Math.sqrt(Math.pow(lng1 - lng2,  2) + Math.pow(lat1 - lat2, 2));

        //returns euclidean distance value with OK 200 level
        return dist;

    }

    /**
     * handles POST request to api/v1/isCloseTo
     * reads in json file with 2 positions
     * calculates the euclidean distance like distanceTo (if valid)
     * and returns true or false based on how close the positions were (at least, or under 0.00015)
     */
    @PostMapping("/isCloseTo")
    public boolean isCloseTo(@RequestBody DistanceTo distanceTo) {

        //checks whether either positions were valid inputs or not (empty field is invalid)
        if (distanceTo.getPosition1()==null || distanceTo.getPosition2()==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        Position p1 = distanceTo.getPosition1();
        Position p2 = distanceTo.getPosition2();

        //checks for invalidity on all given latitudes or longitudes
        if (p1.getLng() == null || p1.getLat() == null || p2.getLng() == null || p2.getLat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        //extracts coordinates of the 2 positions for calculation
        double lng1 = p1.getLng();
        double lat1 = p1.getLat();
        double lng2 = p2.getLng();
        double lat2 = p2.getLat();

        if (!(lng1 >= -4 && lng1 <= -2 && lat1 >= 55 && lat1 <= 57 && lng2 >= -4 && lng2 <= -2 && lat2 >= 55 && lat2 <= 57)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinates");
        }

        //calculates euclidean distance of the 2 positions
        double dist = Math.sqrt(Math.pow(lng1 - lng2,  2) + Math.pow(lat1 - lat2, 2));

        //if the distance was under 0.00015, return true (considered to be close)
        //if distance was over or equal to 0.00015, return false
        if (dist<0.00015) {
            return true;
        }
        else {
            return false;
        }
    }

    /**
     * handles POST request to api/v1/nextPosition
     * reads in json file with a starting position and angle
     * calculates next position (1 step) of drone, using the given position and angle (if valid)
     */
    @PostMapping("/nextPosition")
    public String nextPosition(@RequestBody NextPosition values) {

        //checks if starting position or angle are valid
        if (values.getStart()==null || values.getAngle()==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }
        else if (!(values.getAngle()%22.5==0)) { //the angle value must be a multiple of 22.5, as it follows a 16-point direction
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid input");
        }

        Position s = values.getStart();
        double angle = values.getAngle();

        //checks whether the starting position coordinates are valid or not
        if (s.getLng() == null || s.getLat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        //extracts starting position coordinates for calculation
        double lng = s.getLng();
        double lat = s.getLat();

        if (!(lng >= -4 && lng <= -2 && lat >= 55 && lat <= 57)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinates");
        }

        //calculates longitude and latitude for the estimated next step
        double nextLng = lng + 0.00015*Math.cos(angle);
        double nextLat = lat + 0.00015*Math.sin(angle);

        //returns calculated coordinates as string
        return "{ \"lng\": " + nextLng + ", \"lat\": " + nextLat + " }";
        //"{ \"lng\": " + nextLng + ", \"lat\": " + nextLat + " }";
    }

    public Position nextPositionObj(NextPosition values) {

        //checks if starting position or angle are valid
        if (values.getStart()==null || values.getAngle()==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }
        else if (!(values.getAngle()%22.5==0)) { //the angle value must be a multiple of 22.5, as it follows a 16-point direction
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid input");
        }

        Position s = values.getStart();
        double angle = values.getAngle();

        //checks whether the starting position coordinates are valid or not
        if (s.getLng() == null || s.getLat() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        //extracts starting position coordinates for calculation
        double lng = s.getLng();
        double lat = s.getLat();

        if (!(lng >= -4 && lng <= -2 && lat >= 55 && lat <= 57)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid coordinates");
        }

        //calculates longitude and latitude for the estimated next step
        double angleRad = Math.toRadians(angle);
        double nextLng = lng + 0.00015*Math.cos(angleRad);
        double nextLat = lat + 0.00015*Math.sin(angleRad);

        //returns calculated coordinates as string
        return new Position(nextLng, nextLat);
    }

    /**
     * handles POST request to api/v1/isInRegion
     * reads in json file with current position, region name, and region coordinate as a polygon
     * calculates whether the current position is in the polygon or not
     * by using ray casting (if the values are valid)
     */
    @PostMapping("/isInRegion")
    public Boolean isInRegion(@RequestBody IsInRegion values) {

        //checks if the current position is valid or not
        if (values.getPosition()==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        Position pos = values.getPosition();

        //checks if coordinates for current position and region are valid
        if (pos.getLng() == null || pos.getLat() == null || values.getRegion()==null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        //extract current position coordinates for calculation
        double lng = pos.getLng();
        double lat = pos.getLat();

        Region region = values.getRegion();

        //checks if region name and its polygon vertices are valid
        if (region.getName()==null || region.getName().isEmpty() || region.getVertices()==null || region.getVertices().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        List<Position> vertices = region.getVertices();

        //extracts first and last polygon coordinates to check if the polygon closes
        Position first = vertices.get(0);
        Position last = vertices.get(vertices.size()-1);

        //if the number of polygon coordinates are less or equal to 3, it cannot be a valid polygon
        //since the smallest point polygon is a triangle with 4 points, including the closing point
        if (vertices.size() <= 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid polygon");
        }
        //if the first and last coordinates dont match, the polugon does not close
        else if (!first.getLat().equals(last.getLat()) || !first.getLng().equals(last.getLng())) {
            throw  new ResponseStatusException(HttpStatus.BAD_REQUEST, "Polygon is not closed");
        }

        //used for ray casting later
        boolean inPolygon = false;

        //ray casting is performed to tell if the coordinate is in the polygon or not
        for (int i=0; i<vertices.size()-1; i++) {
            Position v1 = vertices.get(i); //extract vertice of polygon and its next vertice
            Position v2 = vertices.get(i+1);

            //checks if the coordinates of the 2 selected vertices are valid
            if (v1.getLng() == null || v1.getLat() == null || v2.getLng() == null || v2.getLat() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
            }

            //extracts coordinate of the 2 selected vertices
            double x1 = v1.getLng();
            double y1 = v1.getLat();
            double x2 = v2.getLng();
            double y2 = v2.getLat();

            if ((y1 > lat) != (y2 > lat)) { //consider whether the current point's latitude is within the 2 selected vertice's latitudes
                double slope = (y1 - y2)/(x1 - x2); //calculate slope of selected vertices
                double xValue = (lat - y1)/slope + x1; //find x (longitude) where the polygon edge crosses the current point's latitude
                if (lng < xValue) { //if current point's longitude is to the left of the calculated longitude
                    inPolygon = !inPolygon; //switch inPolygon boolean which is initially set false (if this happens an odd number of times,
                    //the current point is in the polygon)
                }
                //if current longitude and calculated longitude are the same, the current point is on the polygon's edge
                else if (lng == xValue) { //in this case where it is on the border, the point is always considered to be inside the polygon
                    return true;
                }
            }
        }


        return inPolygon; //if the current point was not on the border, returns inPolygon

    }

    @GetMapping("/dronesWithCooling/{state}")
    public List<Integer> dronesWithCooling(@PathVariable boolean state) {

        RestTemplate restTemplate = new RestTemplate();
        String url = ilpEndpoint + "/drones";

        Drone[] drones = restTemplate.getForObject(url, Drone[].class);

        List<Integer> dronesWithCooling = new ArrayList<Integer>();

        if (drones != null) {
            for (Drone d : drones) {
                if (d.getCapability()!=null && d.getCapability().getCooling()==state) {
                    dronesWithCooling.add(d.getId());
                }
            }
        }

        return dronesWithCooling;

    }

    @GetMapping("/droneDetails/{state}")
    public Drone droneDetails(@PathVariable int state) {

        RestTemplate restTemplate = new RestTemplate();
        String url = ilpEndpoint + "/drones";

        Drone[] drones = restTemplate.getForObject(url, Drone[].class);

        Drone droneDetail = null;
        if (drones != null) {
            for (Drone d : drones) {
                if (d.getId()==state) {
                    droneDetail = d;
                }
            }
            if (droneDetail==null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "drone id not found");
            }
        }

        return droneDetail;

    }

    @GetMapping("/queryAsPath/{attName}/{attValue}")
    public List<Integer> queryAsPath(@PathVariable String attName, @PathVariable String attValue) {

        RestTemplate restTemplate = new RestTemplate();
        String url = ilpEndpoint + "/drones";

        Drone[] drones = restTemplate.getForObject(url, Drone[].class);

        List<Integer> dronesWithAttribute = new ArrayList<Integer>();


        if  (drones != null) {
            attName = attName.toLowerCase();

            for (Drone d : drones) {
                String value = null;
                boolean isDouble = false;

                switch (attName) {
                    case "cooling":
                        value = Boolean.toString(d.getCapability().getCooling());
                        break;
                    case "heating":
                        value = Boolean.toString(d.getCapability().getHeating());
                        break;
                    case "capacity":
                        value = String.valueOf(d.getCapability().getCapacity());
                        isDouble = true;
                        break;
                    case "maxmoves":
                        value = String.valueOf(d.getCapability().getMaxMoves());
                        break;
                    case "costpermove":
                        value = String.valueOf(d.getCapability().getCostPerMove());
                        isDouble = true;
                        break;
                    case "costinitial":
                        value = String.valueOf(d.getCapability().getCostInitial());
                        isDouble = true;
                        break;
                    case "costfinal":
                        value = String.valueOf(d.getCapability().getCostFinal());
                        isDouble = true;
                        break;
                    case "name":
                        value  = d.getName();
                    default:
                        break;
                }
                if  (isDouble) {
                    if (Double.parseDouble(attValue) == Double.parseDouble(value)) {
                        dronesWithAttribute.add(d.getId());
                    }
                }
                else if (attValue.equals(value)) {
                    dronesWithAttribute.add(d.getId());

                }
            }
        }

        return  dronesWithAttribute;
    }

    @PostMapping("/query")
    public List<Integer> query(@RequestBody List<Query> queries) {

        RestTemplate restTemplate = new RestTemplate();
        String url = ilpEndpoint + "/drones";
        Drone[] drones = restTemplate.getForObject(url, Drone[].class);

        List<Integer> validIds = new ArrayList<Integer>();

        for (Drone d : drones) {
            Boolean AddDrone = true;

            for (Query q : queries) {
                String value = null;

                String att = q.getAttribute();
                String op = q.getOperator();
                String val = q.getValue();

                switch (att) {
                    case "cooling":
                        value = Boolean.toString(d.getCapability().getCooling());
                        break;
                    case "heating":
                        value = Boolean.toString(d.getCapability().getHeating());
                        break;
                    case "capacity":
                        value = String.valueOf(d.getCapability().getCapacity());
                        break;
                    case "maxmoves":
                        value = String.valueOf(d.getCapability().getMaxMoves());
                        break;
                    case "costpermove":
                        value = String.valueOf(d.getCapability().getCostPerMove());
                        break;
                    case "costinitial":
                        value = String.valueOf(d.getCapability().getCostInitial());
                        break;
                    case "costfinal":
                        value = String.valueOf(d.getCapability().getCostFinal());
                        break;
                    default:
                        break;
                }

                switch (op) {
                    case "=":
                        if (!value.equalsIgnoreCase(val)) {
                            AddDrone = false;
                        }
                        break;
                    case "!=":
                        if (value.equalsIgnoreCase(val)) {
                            AddDrone = false;
                        }
                        break;
                    case "<":
                        try {
                            double d1 = Double.parseDouble(value);
                            double d2 = Double.parseDouble(val);
                            if (!(d1 < d2)) {
                                AddDrone = false;
                            }
                        } catch (NumberFormatException e) {
                            AddDrone = false;
                        }
                        break;
                    case "<=":
                        try {
                            double d1 = Double.parseDouble(value);
                            double d2 = Double.parseDouble(val);
                            if (!(d1 <= d2)) {
                                AddDrone = false;
                            }
                        } catch (NumberFormatException e) {
                            AddDrone = false;
                        }
                        break;
                    case ">":
                        try {
                            double d1 = Double.parseDouble(value);
                            double d2 = Double.parseDouble(val);
                            if (!(d1 > d2)) {
                                AddDrone = false;
                            }
                        } catch (NumberFormatException e) {
                            AddDrone = false;
                        }
                        break;
                    case ">=":
                        try {
                            double d1 = Double.parseDouble(value);
                            double d2 = Double.parseDouble(val);
                            if (!(d1 >= d2)) {
                                AddDrone = false;
                            }
                        } catch (NumberFormatException e) {
                            AddDrone = false;
                        }
                        break;
                    default:
                        break;

                }
            }
            if (AddDrone) {
                validIds.add(d.getId());
            }
        }
        return validIds;
    }

    @PostMapping("/queryAvailableDrones")
    public List<Integer> queryAvailableDrones(@RequestBody List<MedDispatchRec> dispatchRecs) {
        RestTemplate restTemplate = new RestTemplate();
        String url = ilpEndpoint + "/drones";
        Drone[] drones = restTemplate.getForObject(url, Drone[].class);

        RestTemplate restTemplate2 = new RestTemplate();
        String url2 = ilpEndpoint + "/drones-for-service-points";
        ServicePointDrone[] servicePoints = restTemplate2.getForObject(url2, ServicePointDrone[].class);

        List<Integer> validIds = new ArrayList<Integer>();

        for (Drone d : drones) {
            Boolean AddDrone = true;
            double maxCost = ((d.getCapability().getMaxMoves() * d.getCapability().getCostPerMove())
                    + d.getCapability().getCostInitial() + d.getCapability().getCostFinal());
            double maxCostTotal = 0;
            double totalCapacity = 0;

            for (MedDispatchRec rec : dispatchRecs) {
                Requirements req = rec.getRequirements();

                List<Query> queries = new ArrayList<>();
                /*if (req.getCapacity() > 0)
                    queries.add(new Query("capacity", ">=", String.valueOf(req.getCapacity())));*/
                if (req.getCooling())
                    queries.add(new Query("cooling", "=", "true"));
                if (req.getHeating())
                    queries.add(new Query("heating", "=", "true"));

                List<Integer> matchingIds = query(queries);
                if (!matchingIds.contains(d.getId())) {
                    AddDrone = false;
                    break;
                }

                if (req.getCapacity() > 0) {
                    totalCapacity += req.getCapacity();
                }

                maxCostTotal += req.getMaxCost();
                //System.out.println("Rec ID " + rec.getId() + " => maxCost = " + req.getMaxCost());
                /*
                if (req.getMaxCost() > 0) {
                    double maxCost = ((d.getCapability().getMaxMoves() * d.getCapability().getCostPerMove())
                            + d.getCapability().getCostInitial() + d.getCapability().getCostFinal());
                    if (maxCost > req.getMaxCost()) { //not >= because im working out for <=
                    AddDrone = false;
                    }
                } */

                Boolean available = false;

                for (ServicePointDrone s : servicePoints) {
                    for (DroneWithAvailability dwa : s.getDrones()) {
                        if (Integer.parseInt(dwa.getId()) == d.getId()) {
                            for (DroneAvailability da : dwa.getAvailability()) {
                                boolean matchesDate = rec.getDate() == null || da.getDayOfWeek() == rec.getDate().getDayOfWeek();

                                boolean matchesTime = true; //if time null then true by default
                                if (rec.getTime() != null) {
                                    matchesTime = !rec.getTime().isBefore(da.getFrom()) && !rec.getTime().isAfter(da.getUntil());
                                }

                                if (matchesDate && matchesTime) {
                                    available = true;
                                    break;
                                }
                            }


                        }
                        if (available) {
                            break;
                        }
                    }
                    if (available) {
                        break;
                    }
                }
                if (!available) {
                    AddDrone = false;
                    break;
                }

            }
            if (totalCapacity > d.getCapability().getCapacity()) {
                AddDrone = false;
            }

            if (maxCostTotal > maxCost) {
                AddDrone = false;
            }

            if (AddDrone) {
                validIds.add(d.getId());
            }
        }
        return validIds;
    }

    @PostMapping("/calcDeliveryPath")
    public CalcResult calcDeliveryPath(@RequestBody List<MedDispatchRec> dispatches) {
        RestTemplate droneRt = new RestTemplate();
        RestTemplate servicePointDroneRt = new RestTemplate();
        RestTemplate servicePointRt = new RestTemplate();
        RestTemplate restrictedRt = new RestTemplate();

        String droneURL = ilpEndpoint + "/drones";
        String servicePointDroneURL = ilpEndpoint + "/drones-for-service-points";
        String servicePointURL =  ilpEndpoint + "/service-points";
        String restrictedURL = ilpEndpoint + "/restricted-areas";

        Drone[] drone = droneRt.getForObject(droneURL, Drone[].class);
        ServicePointDrone[] servicePointDrones = servicePointDroneRt.getForObject(servicePointDroneURL, ServicePointDrone[].class);
        ServicePoints[]  servicePoints = servicePointRt.getForObject(servicePointURL, ServicePoints[].class);
        RestrictedAreas[] restrictedAreas = restrictedRt.getForObject(restrictedURL, RestrictedAreas[].class);

        double totalCost = 0;
        int totalMoves = 0;

        Map<ServicePoints, List<MedDispatchRec>> dispatchGroups = new TreeMap<>(Comparator.comparingInt(ServicePoints::getId));

        for (MedDispatchRec mdr : dispatches) { //first loop, determine which dispatch belongs to which sp
            double dispLng = mdr.getDelivery().getLng();
            double dispLat = mdr.getDelivery().getLat();

            Position dispPos = new Position(dispLng, dispLat);

            ServicePoints closestSP = null;
            double minDistance = Double.MAX_VALUE;

            for (ServicePoints sp : servicePoints) {

                double serviceLng = sp.getLocation().getLng();
                double serviceLat = sp.getLocation().getLat();

                Position servicePos = new Position(serviceLng, serviceLat);

                DistanceTo bothPos = new DistanceTo(dispPos, servicePos);
                double distance = distanceTo(bothPos);

                if (distance < minDistance) {
                    minDistance = distance;
                    closestSP = sp;
                }
            }
            if (closestSP != null) {
                dispatchGroups.computeIfAbsent(closestSP, k -> new ArrayList<>()).add(mdr);
            }
        }

        //---------------- filter available drones, so only ones assigned to correct sp remain
        List<DronePath> allPaths = new ArrayList<>();

        for (Map.Entry<ServicePoints, List<MedDispatchRec>> entry : dispatchGroups.entrySet()) { //base loop, loops for each service point

            //System.out.println("base loop ran");//------------------------ debug

            ServicePoints sp = entry.getKey();
            List<MedDispatchRec> mdrListAll = entry.getValue();

            Position spPos = new Position(sp.getLocation().getLng(), sp.getLocation().getLat()); //coordinate of service point

            Map<LocalDate, List<MedDispatchRec>> dispatchesByDate = mdrListAll.stream()
                    .collect(Collectors.groupingBy(
                            mdr -> mdr.getDate() != null ? mdr.getDate() : LocalDate.MIN,
                            TreeMap::new,
                            Collectors.toList()
                    ));

            // Process dispatches for each date
            for (Map.Entry<LocalDate, List<MedDispatchRec>> dateEntry : dispatchesByDate.entrySet()) { // new loop: per day in week
                LocalDate currentDate = dateEntry.getKey();
                List<MedDispatchRec> mdrList = dateEntry.getValue();

                //System.out.println("Processing dispatches for date: " +
                        //(currentDate.equals(LocalDate.MIN) ? "Unscheduled" : currentDate));

                List<Integer> availableDroneIdAll = queryAvailableDrones(mdrList);
                List<Integer> availableDroneId = new ArrayList<>();

                if (availableDroneIdAll.size() > 0) { //if worth checking
                    for (int i = 0; i < availableDroneIdAll.size(); i++) { //loop through ALL available regardless of service point
                        for (ServicePointDrone spd : servicePointDrones) {
                            if (spd.getServicePointId() == sp.getId()) { //target drones from target service point
                                for (DroneWithAvailability dwa : spd.getDrones()) {
                                    if (dwa.getId().equals((availableDroneIdAll.get(i).toString()))) { //if drone is assigned to correct service point, add
                                        availableDroneId.add(availableDroneIdAll.get(i));
                                    }
                                }
                            }
                        }
                    }
                }

                if (availableDroneId.isEmpty()) {//ADD STUFF HERE if dispatch list should be split when called to queryAvailableDrones
                    // if it is the case, we gotta change the way we loop things after
                }
                //I need to add another loop here to loop for per day of week
                //----------------- start of delivery route implementation

                while (!mdrList.isEmpty()) { //big loop: do it until dispatch list is empty

                    //System.out.println("big loop ran");//------------------------ debug

                    if (availableDroneId.isEmpty()) { // if something happens and not enough drones for all deliveries, print this to check
                        //System.out.println("not enough drones to complete deliveries...");//------------------------ debug
                    }

                    double closest = Double.MAX_VALUE;
                    MedDispatchRec closestDelivery = null;
                    for (MedDispatchRec mdr : mdrList) {
                        Position deliveryPos = new Position(mdr.getDelivery().getLng(), mdr.getDelivery().getLat());
                        if (distanceTo(new DistanceTo(deliveryPos, spPos)) < closest) { //find shortest distanced delivery from service point
                            closest = distanceTo(new DistanceTo(deliveryPos, spPos));
                            closestDelivery = mdr;
                        }
                    }

                    if (closestDelivery != null) {
                        //exit or error if closestDelivery is null till the end?
                    }

                    //int closestDeliveryId = closestDelivery.getId();
                    //mdrList.removeIf(mdr -> mdr.getId() == closestDeliveryId);

                    //----------- best fit drone selection (currently lowest maxMoves)

                    Drone selectedDrone = null;
                    int selectedDroneId = 0;
                    double criteriaCostPerMove = Double.MAX_VALUE;
                    int criteriaMaxMoves = Integer.MAX_VALUE; // for now this is going to be the drone with least costPerMove
                    for (int i = 0; i < availableDroneId.size(); i++) {
                        Drone currentDrone = null;
                        for (Drone d : drone) {
                            if (d.getId() == availableDroneId.get(i)) {
                                currentDrone = d;
                                break;
                            }
                        }
                        if (currentDrone.getCapability().getMaxMoves() < criteriaMaxMoves) {
                            criteriaMaxMoves = currentDrone.getCapability().getMaxMoves();
                            selectedDrone = currentDrone;
                            selectedDroneId = availableDroneId.get(i);
                        }
                    }

                    if (selectedDrone == null) {
                        //System.out.println("ran out of drones");//------------------------ debug
                        break;
                    }

                    availableDroneId.remove(Integer.valueOf(selectedDroneId));

                    //-----------------

                    int movesRemaining = selectedDrone.getCapability().getMaxMoves();
                    double costPerMove = selectedDrone.getCapability().getCostPerMove();
                    double costInitial = selectedDrone.getCapability().getCostInitial();
                    double costFinal = selectedDrone.getCapability().getCostFinal();
                    Position prevPos = null;
                    Position currentPos = new Position(sp.getLocation().getLng(), sp.getLocation().getLat());
                    Position startPos = new Position(sp.getLocation().getLng(), sp.getLocation().getLat()); //starting position (service point)
                    Position nextPos = new Position(closestDelivery.getDelivery().getLng(), closestDelivery.getDelivery().getLat()); //target
                    boolean returnedOnFirst = true;

                    List<Position> runPath = new ArrayList<>(); //path for this delivery sequence
                    double runCost = 0;
                    int runMoves = 0;

                    String state = "initial";
                    boolean outOfMoves = false;

                    DronePath dronePath = new DronePath(0, new ArrayList<>());
                    List<DeliveryRecord> deliveries = new ArrayList<>();
                    DeliveryRecord delivery = new DeliveryRecord(0, new ArrayList<>());

                    boolean resetDeliveryId = true;
                    int closestDeliveryIdCache = 0;

                    while (!outOfMoves) { //loop until out of fuel

                        //System.out.println("drone path calculation ran");//------------------------ debug

                        int closestDeliveryId = closestDelivery.getId();

                        if (resetDeliveryId) {
                            closestDeliveryIdCache = closestDeliveryId;
                            resetDeliveryId = false;
                        }

                        if (state.equals("initial")) {
                            runCost += costInitial;
                            state = "moving";

                        } else if (state.equals("moving")) {

                            List<Position> pathToNext = getPath(currentPos, nextPos);
                            List<Position> pathToHome = getPath(nextPos, startPos);
                            List<Position> pathToHomeFromHere = getPath(currentPos, startPos);

                            //System.out.println((pathToNext.size() + pathToHome.size() + 1) + ", " + movesRemaining);//------------------------ debug

                            if ((pathToNext.size() + pathToHome.size() + 1) > movesRemaining) { //abort, since not enough moves remain
                                runPath.addAll(pathToHomeFromHere); //add drones path to runPath, current cost to runCost, moves used to runMoves

                                if (!deliveries.isEmpty()) {
                                    DeliveryRecord lastDelivery = deliveries.get(deliveries.size() - 1);
                                    lastDelivery.getFlightPath().addAll(runPath);
                                } else {
                                    //System.out.println("no deliveries");//------------------------ debug
                                    break;
                                }

                                movesRemaining -= pathToHomeFromHere.size();
                                runCost += costPerMove * pathToHomeFromHere.size() + costFinal;
                                runMoves += pathToHomeFromHere.size();

                                runPath.clear();
                                outOfMoves = true;
                            } else { //don't abort, since we have enough moves to complete this
                                //List<Position> pathToNextCache = getPath(currentPos, nextPos);

                                currentPos = nextPos; //since we can continue, set current position to previous target

                                //System.out.println("mdr list: " + mdrList);

                                mdrList.removeIf(mdr -> mdr.getId() == closestDeliveryId);

                                //System.out.println("mdr list: " + mdrList);

                                if (mdrList.isEmpty()) { //if we need to send drone back early, run this

                                    System.out.println("no more deliveries, aborting...");//------------------------ debug
                                    runPath.addAll(pathToNext);

                                    if (!runPath.isEmpty()) { //aborted so hover once
                                        runPath.add(runPath.get(runPath.size() - 1));
                                    }
                                    runCost += costPerMove;
                                    runMoves += 1;

                                    runPath.addAll(pathToHome);

                                    //System.out.println((runPath.size()));

                                    //List<Position> lastList = (List<Position>) deliveries.get(deliveries.size()-1);
                                    //lastList.addAll(runPath);

                                    //delivery.setDeliveryId(closestDeliveryId);
                                    //delivery.setFlightPath(runPath);

                                    DeliveryRecord newDelivery = new DeliveryRecord(closestDeliveryIdCache, new ArrayList<>(runPath));
                                    deliveries.add(newDelivery);

                                    resetDeliveryId = true;

                                    int minusStep = 1;
                                    if (returnedOnFirst) {minusStep = 2;} //if we only one delivery in the first place

                                    movesRemaining -= (runPath.size() -minusStep);
                                    runCost += costPerMove * (runPath.size() -minusStep) + costFinal;
                                    runMoves += (runPath.size() -minusStep);

                                    runPath.clear();
                                    outOfMoves = true;
                                    break;
                                }

                                closestDelivery = getNextPosition(currentPos, mdrList);

                                nextPos = new Position(closestDelivery.getDelivery().getLng(), closestDelivery.getDelivery().getLat()); //after getting next
                                // delivery mdr, use its position for next target

                                runPath.addAll(pathToNext); //add drones path to runPath, current cost to runCost, moves used to runMoves
                                movesRemaining -= (pathToNext.size() -1);
                                runCost += costPerMove * (pathToNext.size() -1);
                                runMoves += (runPath.size() -1);
                                state = "hovering";
                            }
                        } else if (state.equals("hovering")) {
                            returnedOnFirst = false;

                            //System.out.println("hovering ran");//------------------------ debug
                            if (!runPath.isEmpty()) {
                                runPath.add(runPath.get(runPath.size() - 1));
                            }
                            runCost += costPerMove;
                            runMoves += 1;

                            //delivery.setDeliveryId(closestDeliveryId);
                            //delivery.setFlightPath(runPath);

                            DeliveryRecord newDelivery = new DeliveryRecord(closestDeliveryIdCache, new ArrayList<>(runPath));
                            deliveries.add(newDelivery);

                            resetDeliveryId = true;

                            //System.out.println("deliveries: " + delivery);//------------------------ debug

                            runPath.clear();

                            state = "moving";

                        }
                    }

                    dronePath.setDroneId(selectedDroneId);
                    dronePath.setDeliveries(deliveries);

                    totalCost += runCost;
                    totalMoves += runMoves;

                    System.out.println("totalCost: " + totalCost);
                    System.out.println("totalMoves: " + totalMoves);

                    allPaths.add(dronePath);

                } //end of big loop (all dispatches in one service point)

            } //end of per day in week loop

        } //end of base loop (per service point)

        CalcResult result = new CalcResult(totalCost, totalMoves, allPaths);
        return result;

        //------------
    }

    public List<Position> getPath(Position start, Position goal) {

        double prevAngle = 0;
        double angleCache = 0;

        //System.out.println("getPath called");//------------------------ debug
        Position current = start;
        int moves = 0;
        boolean hadToDivert = false;
        double[] possibleAngles = {0, 22.5, -22.5, 45, -45, 67.5, -67.5, 90, -90, 112.5, -112.5, 135, -135, 157.5, -157.5, 180};
                //{0, 22.5, -22.5, 45, -45, 67.5, -67.5, 90, -90, 112.5, -112.5, 135, -135, 157.5, -157.5, 180};
                //{0, 22.5, 45, 67.5, 90, 112.5, 135, 157.5, 180, 202.5, 225, 247.5, 270, 292.5, 315, 337.5};
                //{180, -157.5, 157.5, -135, 135, -112.5, 112.5, -90, 90, -67.5, 67.5, -45, 45, -22.5, 22.5, 0};
                //ill try implement where, if cant go, use previous angle till i can go, if i can go, clear cache
        RestTemplate restrictedRt = new RestTemplate();
        String restrictedURL = ilpEndpoint + "/restricted-areas";
        RestrictedAreas[] restrictedAreas = restrictedRt.getForObject(restrictedURL, RestrictedAreas[].class);

        List<Position> path = new ArrayList<>();

        //System.out.println("thisRan1");
        while (!isCloseTo(new DistanceTo(current, goal))) {
            double bestAngle = 0;
            double bestAngleAny = 0;
            double firstAngle = 0;
            boolean nothingFound = true;


            double minDist = Double.MAX_VALUE;
            double minDistAny = Double.MAX_VALUE;

            boolean saveFirstAngle = true;

            for (double a : possibleAngles) {

                /*
                if (hadToDivert) {
                    a += (360-prevAngle);
                }
                else {
                    a += prevAngle;
                }*/

                a = prevAngle + a;
                boolean restricted = false;
                Position next = nextPositionObj(new NextPosition(current, (a)));
                double dist = distanceTo(new DistanceTo(next, goal));
                double distAny = distanceTo(new DistanceTo(next, goal));
                List<Position> restrictedZone = new ArrayList<>();

                //System.out.println("thisRan2");
                for (RestrictedAreas ra : restrictedAreas) {
                    //System.out.println("thisRan3");
                    for (Location l : ra.getVertices()) {
                        restrictedZone.add(new Position(l.getLng(), l.getLat()));
                    }
                    //System.out.println("thisRan3.5");
                    restricted = isInRegion(new IsInRegion(next, new Region(ra.getName(), restrictedZone)));
                    if (!restricted) {
                        restricted = pathCrossesRegion(current, next, new Region(ra.getName(), restrictedZone));
                    }
                    if (restricted) { //remove if causing issues cuz it sometimes loops
                        //System.out.println("restricted break loop");

                        break;
                    }
                    restrictedZone.clear();

                }
                //System.out.println("thisRan4");

                if (dist < minDist && !restricted) {
                    minDist = dist;
                    bestAngle = a;
                    nothingFound = false;
                }
                if (!restricted && saveFirstAngle) {
                    //System.out.println("thisRan4.5");
                    firstAngle = a;
                    saveFirstAngle = false;
                }
                if (distAny < minDistAny) {
                    minDistAny = distAny;
                    bestAngleAny = a;
                }
            }
            //System.out.println("thisRan5");

            if (bestAngleAny!=bestAngle) { //if this triggers, it means the best final angle was in a restricted region
                hadToDivert = true;
                angleCache = bestAngle;
                prevAngle = firstAngle;
                current = nextPositionObj(new NextPosition(current, firstAngle));
                //System.out.println(firstAngle + " had to divert"); //------------------------ debug
            }
            else {
                hadToDivert = false;
                prevAngle = bestAngle;
                current = nextPositionObj(new NextPosition(current, bestAngle));
                //System.out.println(bestAngle); //------------------------ debug
            }

            //System.out.println("previous angle: " + prevAngle);
            //System.out.println("best angle: " + bestAngle); //------------------------ debug
            //current = nextPositionObj(new NextPosition(current, bestAngle));
            moves++;
            path.add(new Position(current.getLng(), current.getLat()));
            if (nothingFound) break;

//------------
            /*List<Position> restrictedZone2 = new ArrayList<>();
            for (RestrictedAreas ra : restrictedAreas) {
                for (Location l : ra.getVertices()) {
                    restrictedZone2.add(new Position(l.getLng(), l.getLat()));
                }
                Boolean restricted2 = isInRegion(new IsInRegion(current, new Region(ra.getName(), restrictedZone2)));
                System.out.println("inRestricted?: " + restricted2);
                restrictedZone2.clear();
            }*/
//-------------
            if (moves > 100000) {
                System.out.println("too many moves");
                break;
            }
        }

        System.out.println("getPath calculation ran");
        return path;
    }

    public MedDispatchRec getNextPosition(Position start, List<MedDispatchRec> goal) {
        double closest = Double.MAX_VALUE;
        MedDispatchRec closestNextDelivery = null;
        for (MedDispatchRec mdr : goal) {
            Position deliveryPos = new Position(mdr.getDelivery().getLng(), mdr.getDelivery().getLat());
            if (distanceTo(new DistanceTo(start, deliveryPos))<closest) { //find shortest distanced Position in goal from start
                closest = distanceTo(new DistanceTo(start, deliveryPos));
                closestNextDelivery = mdr;
            }
        }
        if (closestNextDelivery != null) {
            //error
        }

        System.out.println("getNextPosition ran");
        return closestNextDelivery;
    }

/*
    @PostMapping("/calcDeliveryPathAsGeoJson")
    public Map<String, Object> calcDeliveryPathAsGeoJson(@RequestBody List<MedDispatchRec> dispatches) {
        CalcResult result = calcDeliveryPath(dispatches);

        List<List<Double>> coords = new ArrayList<>();

        if (!result.getDronePaths().isEmpty()) {
            DronePath path = result.getDronePaths().get(0);

            for (DeliveryRecord delivery : path.getDeliveries()) {
                for (Position pos : delivery.getFlightPath()) {
                    coords.add(Arrays.asList(pos.getLng(), pos.getLat()));
                }
            }
        }

        Map<String, Object> geoJson = new LinkedHashMap<>();
        geoJson.put("type", "LineString");
        geoJson.put("coordinates", coords);

        return geoJson;
    }
*/

    @PostMapping("/calcDeliveryPathAsGeoJson")
    public Map<String, Object> calcDeliveryPathAsGeoJson(@RequestBody List<MedDispatchRec> dispatches) {

        CalcResult result = calcDeliveryPath(dispatches);

        List<Map<String, Object>> features = new ArrayList<>();

        for (DronePath dronePath : result.getDronePaths()) {

            List<List<Double>> coordList = new ArrayList<>();

            for (DeliveryRecord delivery : dronePath.getDeliveries()) {
                for (Position pos : delivery.getFlightPath()) {
                    coordList.add(Arrays.asList(pos.getLng(), pos.getLat()));
                }
            }

            Map<String, Object> geo = new LinkedHashMap<>();
            geo.put("type", "LineString");
            geo.put("coordinates", coordList);

            Map<String, Object> properties = new LinkedHashMap<>();
            properties.put("droneId", dronePath.getDroneId());

            Map<String, Object> feature = new LinkedHashMap<>();
            feature.put("type", "Feature");
            feature.put("geometry", geo);
            feature.put("properties", properties);

            features.add(feature);
        }

        Map<String, Object> collection = new LinkedHashMap<>();
        collection.put("type", "FeatureCollection");
        collection.put("features", features);

        return collection;
    }


    public Boolean pathCrossesRegion(Position start, Position end, Region region) {
        if (start == null || end == null || region == null ||
                region.getVertices() == null || region.getVertices().size() < 4) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input or invalid polygon");
        }

        if (isInRegion(new IsInRegion(start, region))) {
            return true;
        }
        if (isInRegion(new IsInRegion(end, region))) {
            return true;
        }

        List<Position> vertices = region.getVertices();

        for (int i = 0; i < vertices.size() - 1; i++) {
            Position v1 = vertices.get(i);
            Position v2 = vertices.get(i + 1);

            if (v1.getLat() == null || v1.getLng() == null ||
                    v2.getLat() == null || v2.getLng() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid vertex");
            }

            if (segmentsIntersect(start, end, v1, v2)) {
                return true;
            }
        }

        return false;
    }


    private boolean segmentsIntersect(Position p1, Position p2, Position q1, Position q2) {
        double o1 = orientation(p1, p2, q1);
        double o2 = orientation(p1, p2, q2);
        double o3 = orientation(q1, q2, p1);
        double o4 = orientation(q1, q2, p2);

        if (o1 != o2 && o3 != o4) return true;

        if (o1 == 0 && onSegment(p1, q1, p2)) return true;
        if (o2 == 0 && onSegment(p1, q2, p2)) return true;
        if (o3 == 0 && onSegment(q1, p1, q2)) return true;
        if (o4 == 0 && onSegment(q1, p2, q2)) return true;

        return false;
    }

    private int orientation(Position a, Position b, Position c) {
        double val = (b.getLat() - a.getLat()) * (c.getLng() - b.getLng())
                - (b.getLng() - a.getLng()) * (c.getLat() - b.getLat());
        if (Math.abs(val) < 1e-12) return 0;
        return (val > 0) ? 1 : 2; //1 is clockwise and 2 is counterclockwise
    }

    private boolean onSegment(Position a, Position b, Position c) {
        return b.getLng() <= Math.max(a.getLng(), c.getLng()) &&
                b.getLng() >= Math.min(a.getLng(), c.getLng()) &&
                b.getLat() <= Math.max(a.getLat(), c.getLat()) &&
                b.getLat() >= Math.min(a.getLat(), c.getLat());
    }


    public Boolean pathCrossesRegionManual(Position start, Position end, Region region) { //kinda simple function where it makes smaller steps
        if (start == null || end == null || region == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing input");
        }

        double step = 0.00001;
        double dx = end.getLng() - start.getLng();
        double dy = end.getLat() - start.getLat();
        double distance = Math.sqrt(dx * dx + dy * dy);
        int numSteps = Math.max(1, (int) Math.ceil(distance / step));

        for (int i = 0; i <= numSteps; i++) {
            double t = (double) i / numSteps;
            double lng = start.getLng() + t * dx;
            double lat = start.getLat() + t * dy;
            Position checkPos = new Position(lng, lat);

            IsInRegion test = new IsInRegion(checkPos, region);
            if (isInRegion(test)) {
                return true;
            }
        }

        return false;
    }

    public List<Position> getPath2(Position start, Position goal) {//tried implementing A*, didnt work but dont want to delete

        System.out.println("getPath (A*) called");

        RestTemplate restrictedRt = new RestTemplate();
        String restrictedURL = ilpEndpoint + "/restricted-areas";
        RestrictedAreas[] restrictedAreas = restrictedRt.getForObject(restrictedURL, RestrictedAreas[].class);

        List<Position> path = new ArrayList<>();

        class Node {
            Position pos;
            double g;
            double f;
            Node(Position pos, double g, double f) { this.pos = pos; this.g = g; this.f = f; }
        }

        double[] possibleAngles = {0, 22.5, -22.5, 45, -45, 67.5, -67.5, 90, -90, 112.5, -112.5, 135, -135, 157.5, -157.5, 180};

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
        Map<String, String> cameFrom = new HashMap<>();
        Map<String, Double> gScore = new HashMap<>();

        String startKey = posKey(start);
        gScore.put(startKey, 0.0);
        openSet.add(new Node(start, 0.0, distanceTo(new DistanceTo(start, goal))));

        int maxNodes = 100000;
        int nodesExplored = 0;

        while (!openSet.isEmpty()) {
            if (nodesExplored++ > maxNodes) {
                System.out.println("too many moves! over 100000");
                return path;
            }

            Node currentNode = openSet.poll();
            Position current = currentNode.pos;

            if (isCloseTo(new DistanceTo(current, goal))) {
                List<Position> finalPath = new ArrayList<>();
                String currKey = posKey(current);
                while (cameFrom.containsKey(currKey)) {
                    finalPath.add(0, current);
                    currKey = cameFrom.get(currKey);
                    current = new Position(
                            Double.parseDouble(currKey.split(":")[0]) / 10000.0,
                            Double.parseDouble(currKey.split(":")[1]) / 10000.0
                    );
                }
                finalPath.add(0, start);
                return finalPath;
            }



            for (double angle : possibleAngles) {
                Position neighbor = nextPositionObj(new NextPosition(current, angle));

                boolean restricted = false; // this the restricted are acheck
                for (RestrictedAreas ra : restrictedAreas) {
                    List<Position> restrictedZone = new ArrayList<>();
                    for (Location l : ra.getVertices()) {
                        restrictedZone.add(new Position(l.getLng(), l.getLat()));
                    }
                    restricted = isInRegion(new IsInRegion(neighbor, new Region(ra.getName(), restrictedZone)));
                    if (!restricted) {
                        restricted = pathCrossesRegion(current, neighbor, new Region(ra.getName(), restrictedZone));
                    }
                    if (restricted) break;
                }
                if (restricted) continue;

                String neighborKey = posKey(neighbor);
                double tentativeG = gScore.getOrDefault(posKey(current), 0.0) + 1.0;

                if (!gScore.containsKey(neighborKey) || tentativeG < gScore.get(neighborKey)) {
                    cameFrom.put(neighborKey, posKey(current));
                    gScore.put(neighborKey, tentativeG);
                    double f = tentativeG + distanceTo(new DistanceTo(neighbor, goal));
                    openSet.add(new Node(neighbor, tentativeG, f));
                }
            }
        }

        System.out.println("No path found");
        return path;
    }

    private String posKey(Position p) {
        //return p.getLng() + ":" + p.getLat();
        return Math.round(p.getLng() * 10000) + ":" + Math.round(p.getLat() * 10000);
    }

//--------------------------------------------------------------CW3 ADDITIONAL IMPLEMENTATIONS------------------------------------------------------------

    @GetMapping("/restrictedZones")
    public Map<String, Object> getRestrictedZones() {

        RestTemplate restrictedRt = new RestTemplate();
        String restrictedURL = ilpEndpoint + "/restricted-areas";

        RestrictedAreas[] zones = restrictedRt.getForObject(restrictedURL, RestrictedAreas[].class);

        List<Map<String, Object>> features = new ArrayList<>();

        for (RestrictedAreas zone : zones) {

            List<List<Double>> polygonCoords = new ArrayList<>();

            for (Location v : zone.getVertices()) {
                polygonCoords.add(Arrays.asList(v.getLng(), v.getLat()));
            }

            List<Object> polygon = new ArrayList<>();
            polygon.add(polygonCoords);

            Map<String, Object> geometry = new LinkedHashMap<>();
            geometry.put("type", "Polygon");
            geometry.put("coordinates", polygon);

            Map<String, Object> properties = new LinkedHashMap<>();
            properties.put("id", zone.getId());
            properties.put("name", zone.getName());
            properties.put("lowerLimit", zone.getLimits().getLower());
            properties.put("upperLimit", zone.getLimits().getUpper());

            Map<String, Object> feature = new LinkedHashMap<>();
            feature.put("type", "Feature");
            feature.put("geometry", geometry);
            feature.put("properties", properties);

            features.add(feature);
        }

        Map<String, Object> collection = new LinkedHashMap<>();
        collection.put("type", "FeatureCollection");
        collection.put("features", features);

        return collection;
    }


    @GetMapping("/servicePointsGeoJson")
    public Map<String, Object> getServicePointsGeoJson() {

        RestTemplate rt = new RestTemplate();
        String servicePointURL = ilpEndpoint + "/service-points";

        ServicePoints[] points = rt.getForObject(servicePointURL, ServicePoints[].class);

        List<Map<String, Object>> features = new ArrayList<>();

        for (ServicePoints sp : points) {

            Map<String, Object> geometry = new LinkedHashMap<>();
            geometry.put("type", "Point");
            geometry.put("coordinates", Arrays.asList(sp.getLocation().getLng(), sp.getLocation().getLat()));

            Map<String, Object> properties = new LinkedHashMap<>();
            properties.put("id", sp.getId());
            properties.put("name", sp.getName());
            properties.put("alt", sp.getLocation().getAlt());

            Map<String, Object> feature = new LinkedHashMap<>();
            feature.put("type", "Feature");
            feature.put("geometry", geometry);
            feature.put("properties", properties);

            features.add(feature);
        }

        Map<String, Object> collection = new LinkedHashMap<>();
        collection.put("type", "FeatureCollection");
        collection.put("features", features);

        return collection;
    }

    //---------------------------------------------------- IMPLEMENT TIME AND DISTANCE CALCULATION ----------

    @PostMapping("/calcDeliveryDetailsGeoJson")
    public Map<String, Object> calcDeliveryDetailsGeoJson(@RequestBody List<MedDispatchRec> dispatches) {

        CalcResult result = calcDeliveryPath(dispatches);
        List<Map<String, Object>> features = new ArrayList<>();

        double verticalTimeSec = 10.0;
        double droneSpeed = 6;

        for (DronePath dronePath : result.getDronePaths()) {

            double totalDistanceMeters = 0.0;
            Position prevTotal = null;
            for (DeliveryRecord delivery : dronePath.getDeliveries()) {
                for (Position pos : delivery.getFlightPath()) {
                    if (prevTotal != null) {
                        totalDistanceMeters += haversineDistance(prevTotal.getLat(), prevTotal.getLng(), pos.getLat(), pos.getLng());
                    }
                    prevTotal = pos;
                }
            }
            double totalTimeToReturnHome = (totalDistanceMeters / droneSpeed) + verticalTimeSec * dronePath.getDeliveries().size();

            for (int deliveryIndex = 0; deliveryIndex < dronePath.getDeliveries().size(); deliveryIndex++) {
                DeliveryRecord delivery = dronePath.getDeliveries().get(deliveryIndex);

                List<List<Double>> coordList = new ArrayList<>();
                double distanceToDelivery = 0.0;
                Position prev = null;

                for (Position pos : delivery.getFlightPath()) {
                    coordList.add(Arrays.asList(pos.getLng(), pos.getLat()));

                    if (prev != null) {
                        distanceToDelivery += haversineDistance(prev.getLat(), prev.getLng(), pos.getLat(), pos.getLng());
                    }
                    prev = pos;
                }

                double horizontalTimeSec = distanceToDelivery / droneSpeed;
                double stackedVerticalTimeSec = verticalTimeSec * (deliveryIndex + 1);
                double estimatedTimeToDeliverySec = horizontalTimeSec + stackedVerticalTimeSec;

                Map<String, Object> geometry = new LinkedHashMap<>();
                geometry.put("type", "LineString");
                geometry.put("coordinates", coordList);

                Map<String, Object> properties = new LinkedHashMap<>();
                properties.put("droneId", dronePath.getDroneId());
                properties.put("deliveryId", delivery.getDeliveryId());
                properties.put("estimatedTimeToDeliverySec", estimatedTimeToDeliverySec);
                properties.put("totalDistanceToDeliveryMeters", distanceToDelivery);
                properties.put("totalTimeToReturnHomeSec", totalTimeToReturnHome);

                Map<String, Object> feature = new LinkedHashMap<>();
                feature.put("type", "Feature");
                feature.put("geometry", geometry);
                feature.put("properties", properties);

                features.add(feature);
            }
        }

        Map<String, Object> collection = new LinkedHashMap<>();
        collection.put("type", "FeatureCollection");
        collection.put("features", features);

        return collection;
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }


}

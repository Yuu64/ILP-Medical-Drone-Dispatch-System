let restrictedLayers = [];   // store polygons so they can be removed
let restrictedZonesLoaded = false;

// Setup map
const map = L.map('map').setView([55.944, -3.187], 13);

// Add OpenStreetMap layer
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 22,
}).addTo(map);

// Distinct colors for drones
const colors = [
    "red", "blue", "green", "purple", "orange",
    "teal", "brown", "magenta", "cyan", "yellow"
];

document.getElementById("loadBtn").onclick = loadFlightPaths;

function loadFlightPaths() {
    fetch("http://localhost:8080/api/v1/calcDeliveryPathAsGeoJson", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify([
            {
                "id": 203,
                "requirements": {
                    "capacity": 1.5,
                    "cooling": false
                },
                "delivery": {
                    "lng": -3.1864,
                    "lat": 55.9458
                }
            },
            {
                "id": 204,
                "requirements": {
                    "capacity": 2.0,
                    "cooling": false
                },
                "delivery": {
                    "lng": -3.1879,
                    "lat": 55.94545
                }
            }
        ]) // Or your dispatch payload
    })
        .then(res => res.json())
        .then(drawGeoJson)
        .catch(err => console.error("Error fetching:", err));
}

// Global arrays to store drawn layers
let dronePathLayers = [];
let droneStartMarkers = [];

function drawGeoJson(geoData) {
    const bounds = [];

    // --- Remove previous paths and markers ---
    dronePathLayers.forEach(layer => map.removeLayer(layer));
    dronePathLayers = [];

    droneStartMarkers.forEach(marker => map.removeLayer(marker));
    droneStartMarkers = [];

    // Load a drone icon
    const droneIcon = L.icon({
        iconUrl: "../images/dronePNGbox.png",  // <-- replace with your image file
        iconSize: [50, 50],
        iconAnchor: [-30, 56],
        opacity: 0.7,
    });

    geoData.features.forEach((feature, idx) => {
        const coords = feature.geometry.coordinates.map(c => [c[1], c[0]]);
        const color = colors[idx % colors.length];

        // Draw polyline for the drone's path
        const line = L.polyline(coords, {
            color: color,
            weight: 4,
            opacity: 0.8
        }).addTo(map);

        dronePathLayers.push(line);

        coords.forEach(c => bounds.push(c));

        // Extract drone ID
        const droneId = feature.properties?.droneId ?? "(unknown)";

        // --- Compute midpoint of the polyline ---
        const midIndex = Math.floor(coords.length / 2);
        const midPoint = coords[midIndex];

        // --- Create labeled marker (drone icon + name) ---
        const labeledIconMarker = L.marker(midPoint, {
            icon: droneIcon,
            interactive: false // no clicking
        })
            .addTo(map)
            .bindTooltip(
                `Drone ${droneId}`,
                { permanent: true, direction: "right", offset: [20, 0] }
            );

        droneStartMarkers.push(labeledIconMarker);
    });

    // Fit map to all paths
    if (bounds.length > 0) {
        map.fitBounds(bounds, { padding: [20, 20] });
    }
}



//--------------------------------------------------------------Show Restricted Region Code Bit-----------------

function toggleRestrictedZones() {
    const checked = document.getElementById("toggleZones").checked;

    if (checked) {
        loadRestrictedZones();
    } else {
        clearRestrictedZones();
    }
}

function loadRestrictedZones() {
    if (restrictedZonesLoaded) return; // don't draw twice

    fetch("http://localhost:8080/api/v1/restrictedZones")
        .then(res => res.json())
        .then(data => {
            data.features.forEach(feat => {
                const coords = feat.geometry.coordinates[0].map(c => [c[1], c[0]]);

                const poly = L.polygon(coords, {
                    color: "red",
                    fillColor: "red",
                    fillOpacity: 0.25,
                    weight: 2
                }).bindPopup(
                    `<b>${feat.properties.name}</b><br>
                     Lower: ${feat.properties.lowerLimit}<br>
                     Upper: ${feat.properties.upperLimit}`
                ).addTo(map);

                restrictedLayers.push(poly);
            });

            restrictedZonesLoaded = true;
        })
        .catch(err => console.error("Failed to load restricted zones:", err));
}

function clearRestrictedZones() {
    restrictedLayers.forEach(layer => map.removeLayer(layer));
    restrictedLayers = [];
    restrictedZonesLoaded = false;
}

//------------------------------------------------------------------Code for Adding interface for input-------------------------

let deliveryCount = 0;
let deliveryMarkers = {};

function addDeliveryRow() {
    // Count current delivery rows
    const nextIndex = document.querySelectorAll("#deliveryContainer fieldset").length + 1;

    const container = document.getElementById("deliveryContainer");

    const div = document.createElement("div");
    div.id = `deliveryRow${nextIndex}`;
    div.innerHTML = `
        <fieldset id="deliveryFieldset${nextIndex}" style="margin-bottom:10px; padding:5px;">
          <legend>Delivery ${nextIndex}</legend>
          
          <label>ID: <input type="number" name="id" required></label><br>
          <label>Capacity: <input type="number" step="0.1" name="capacity" required></label><br>

          <label>Date (optional): <input type="date" name="date"></label><br>
          <label>Time (optional): <input type="time" name="time"></label><br>
          <label>Heating (optional): <input type="checkbox" name="heating"></label><br>
          <label>Max Cost (optional): <input type="number" step="0.1" name="maxCost"></label><br>
          <label>Cooling (optional): <input type="checkbox" name="cooling"></label><br>

          <label>Lng: <input type="number" step="0.000001" name="lng"></label><br>
          <label>Lat: <input type="number" step="0.000001" name="lat"></label><br>

          <button type="button" onclick="enablePickLocation(${nextIndex})">Pick Delivery Location</button>
          <button type="button" onclick="removeLocation(${nextIndex})">Remove Location</button>
          <span id="deliveryLocation${nextIndex}"></span><br>

          <button type="button" onclick="removeDeliveryRow('deliveryRow${nextIndex}', ${nextIndex})">Remove Delivery</button>
        </fieldset>
    `;

    container.appendChild(div);
}



function removeDeliveryRow(id, rowIndex) {
    // Remove DOM element
    const row = document.getElementById(id);
    if (row) row.remove();

    // Remove marker
    if (deliveryMarkers[rowIndex]) {
        map.removeLayer(deliveryMarkers[rowIndex]);
        delete deliveryMarkers[rowIndex];
    }

    // 🔄 Renumber remaining delivery rows
    const rows = document.querySelectorAll("#deliveryContainer fieldset");
    rows.forEach((fieldset, i) => {
        const newIndex = i + 1;

        // Update legend
        fieldset.querySelector("legend").textContent = `Delivery ${newIndex}`;

        // Update IDs
        fieldset.id = `deliveryFieldset${newIndex}`;
        fieldset.parentElement.id = `deliveryRow${newIndex}`;

        // Update location span
        const span = fieldset.querySelector(`[id^="deliveryLocation"]`);
        span.id = `deliveryLocation${newIndex}`;

        // Update buttons
        const pickBtn = fieldset.querySelector("button[onclick^='enablePickLocation']");
        pickBtn.setAttribute("onclick", `enablePickLocation(${newIndex})`);

        const removeLocBtn = fieldset.querySelector("button[onclick^='removeLocation']");
        removeLocBtn.setAttribute("onclick", `removeLocation(${newIndex})`);

        const removeBtn = fieldset.querySelector("button[onclick^='removeDeliveryRow']");
        removeBtn.setAttribute("onclick", `removeDeliveryRow('deliveryRow${newIndex}', ${newIndex})`);
    });
}


function sendDeliveries() {
    const rows = document.querySelectorAll("#deliveryContainer fieldset");
    const deliveries = [];

    rows.forEach(row => {
        const id = parseInt(row.querySelector('input[name="id"]').value);
        const capacity = parseFloat(row.querySelector('input[name="capacity"]').value);
        const cooling = row.querySelector('input[name="cooling"]').checked;
        const heating = row.querySelector('input[name="heating"]').checked;
        const date = row.querySelector('input[name="date"]').value || undefined;
        const time = row.querySelector('input[name="time"]').value || undefined;
        const maxCost = parseFloat(row.querySelector('input[name="maxCost"]').value) || undefined;

        // Use manual inputs if present, fallback to dataset
        const lngInput = parseFloat(row.querySelector('input[name="lng"]').value);
        const latInput = parseFloat(row.querySelector('input[name="lat"]').value);

        const lng = !isNaN(lngInput) ? lngInput : parseFloat(row.dataset.lng);
        const lat = !isNaN(latInput) ? latInput : parseFloat(row.dataset.lat);

        if (isNaN(lng) || isNaN(lat)) {
            alert(`Please pick a location on the map or enter coordinates for Delivery ${id}`);
            return;
        }

        const medDispatchRec = {
            id,
            delivery: { lng, lat },
            requirements: { capacity, cooling, heating },
        };

        if (date) medDispatchRec.date = date;
        if (time) medDispatchRec.time = time;
        if (maxCost) medDispatchRec.requirements.maxCost = maxCost;

        deliveries.push(medDispatchRec);
    });

    if (deliveries.length === 0) return;

    fetch("http://localhost:8080/api/v1/calcDeliveryPathAsGeoJson", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(deliveries)
    })
        .then(res => res.json())
        .then(data => drawGeoJson(data))
        .catch(err => console.error(err));

    fetchDeliveryDetails(deliveries);
}


function enablePickLocation(deliveryId) {
    const row = document.getElementById(`deliveryFieldset${deliveryId}`);

    const handler = function(e) {

        if (deliveryMarkers[deliveryId]) {
            map.removeLayer(deliveryMarkers[deliveryId]);
        }

        const marker = L.marker([e.latlng.lat, e.latlng.lng])
            .addTo(map)
            .bindPopup(`Delivery ${deliveryId}`)
            .openPopup();
        deliveryMarkers[deliveryId] = marker;

        row.dataset.lat = e.latlng.lat;
        row.dataset.lng = e.latlng.lng;

        row.querySelector('input[name="lat"]').value = e.latlng.lat.toFixed(6);
        row.querySelector('input[name="lng"]').value = e.latlng.lng.toFixed(6);

        document.getElementById(`deliveryLocation${deliveryId}`).innerText =
            `Lat: ${e.latlng.lat.toFixed(6)}, Lng: ${e.latlng.lng.toFixed(6)}`;

        map.off('click', handler);
    };

    map.on('click', handler);
}



function removeLocation(deliveryId) {
    const row = document.getElementById(`deliveryFieldset${deliveryId}`);
    if (!row) return;

    // Remove marker from map
    if (deliveryMarkers[deliveryId]) {
        map.removeLayer(deliveryMarkers[deliveryId]);
        delete deliveryMarkers[deliveryId];
    }

    row.dataset.lat = '';
    row.dataset.lng = '';

    const span = document.getElementById(`deliveryLocation${deliveryId}`);
    if (span) span.innerText = '';

    const lngInput = row.querySelector('input[name="lng"]');
    const latInput = row.querySelector('input[name="lat"]');
    if (lngInput) lngInput.value = '';
    if (latInput) latInput.value = '';
}



/*
window.onload = () => {
    addDeliveryRow();
    document.querySelector('#deliveryContainer input[name="id"]').value = 1;
    document.querySelector('#deliveryContainer input[name="lng"]').value = -3.1864;
    document.querySelector('#deliveryContainer input[name="lat"]').value = 55.9458;
    document.querySelector('#deliveryContainer input[name="capacity"]').value = 1.0;

    addDeliveryRow();
    document.querySelector('#deliveryContainer input[name="id"]').value = 2;
    document.querySelector('#deliveryContainer input[name="lng"]').value = -3.1879;
    document.querySelector('#deliveryContainer input[name="lat"]').value = 55.94545;
    document.querySelector('#deliveryContainer input[name="capacity"]').value = 1.5;
}*/
// ----------------------------------------- show service points ------

let servicePointsLayer = null;

// Toggle service points on/off
function toggleServicePoints() {
    const checked = document.getElementById('toggleServicePoints').checked;

    if (checked) {
        // Fetch GeoJSON from server endpoint
        fetch('http://localhost:8080/api/v1/servicePointsGeoJson')
            .then(res => res.json())
            .then(data => {
                servicePointsLayer = L.geoJSON(data, {
                    pointToLayer: (feature, latlng) => L.circleMarker(latlng, {
                        radius: 10,           // bigger marker
                        color: 'blue',        // border color
                        fillColor: 'cyan',    // fill color
                        fillOpacity: 0.8,
                        weight: 2
                    }).bindPopup(`Service Point: ${feature.properties.name}`)
                }).addTo(map);
            });
    } else if (servicePointsLayer) {
        // Remove layer if unchecked
        map.removeLayer(servicePointsLayer);
        servicePointsLayer = null;
    }
}

function fetchDeliveryDetails(deliveries) {
    fetch("http://localhost:8080/api/v1/calcDeliveryDetailsGeoJson", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(deliveries)
    })
        .then(res => res.json())
        .then(data => showDeliveryDetails(data))
        .catch(err => console.error(err));
}

function showDeliveryDetails(geoData) {
    const container = document.getElementById("deliveryInfo");
    container.innerHTML = ""; // clear previous

    const groupedByDrone = {};

    geoData.features.forEach(feature => {
        const droneId = feature.properties.droneId;
        if (!groupedByDrone[droneId]) groupedByDrone[droneId] = [];
        groupedByDrone[droneId].push(feature.properties);
    });

    for (const droneId in groupedByDrone) {
        const deliveries = groupedByDrone[droneId];
        const droneDiv = document.createElement("div");
        droneDiv.innerHTML = `<strong>Drone ${droneId}</strong><br>`;
        deliveries.forEach(d => {
            droneDiv.innerHTML += `Delivery ${d.deliveryId}: ${d.estimatedTimeToDeliverySec.toFixed(1)}s, ${d.totalDistanceToDeliveryMeters.toFixed(1)}m<br>`;
        });
        droneDiv.innerHTML += `Time to return: ${deliveries[deliveries.length-1].totalTimeToReturnHomeSec.toFixed(1)}s<br><br>`;
        container.appendChild(droneDiv);
    }
}

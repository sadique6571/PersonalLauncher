# Weather imagery

These are bundled illustrations of conditions, not live camera or satellite feeds of the configured location. Forecast values and day/night state come from Open-Meteo. The widget selects the nearest of eight NASA SVS phases using the mean lunar month. This is approximate.

- `weather_moon_nasa.jpg`: NASA Scientific Visualization Studio, LRO/LOLA/LROC visualization, https://svs.gsfc.nasa.gov/5048/
- nasa_sun.jpg uses NASA/SDO AIA 171 angstrom false-colour data (20 December 2026) from https://sdo.gsfc.nasa.gov/assets/img/latest/latest_512_0171.jpg.
- nasa_moon0 through nasa_moon7 use NASA SVS 2026 frames 0060, 0149, 0237, 0326, 0415, 0503, 0592 and 0680 by Ernie Wright, https://svs.gsfc.nasa.gov/5587/.
- `weather_clouds_noaa.jpg`: NOAA/NWS JetStream, https://www.noaa.gov/sites/default/files/2022-05/Cumulus.jpg
- `weather_overcast_noaa.jpg`: NOAA/NWS JetStream, https://www.noaa.gov/sites/default/files/2022-05/Nimbostratus.jpg
- `weather_storm_noaa.jpg`: NOAA/NWS JetStream, https://www.noaa.gov/sites/default/files/2022-05/Cumulonimbus.jpg
- `weather_fog_noaa.jpg`: NOAA/NWS JetStream, https://www.noaa.gov/sites/default/files/2022-05/fog.jpg

JetStream's educational materials permit reuse: https://www.noaa.gov/jetstream . Credits are also shown in the weather forecast panel. No agency endorsement is implied. Third-party credited rain/snow photos were not included.

Weather background photos and the solar disc are prepared by the weather worker. Background photos are decoded at a bounded size, the solar disc is rendered at 128 × 128, and the cloud symbol uses a 160 × 107 image. Rain and snow overlays use up to 42 drops and 24 flakes. The background animation runs for active precipitation scenes while visible and enabled.

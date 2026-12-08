package uk.ac.chester.fuelaround.data

class SiteService {

    private val endpoints = arrayOf(
        "https://fuelprices.asconagroup.co.uk/newfuel.json", //Ascona
        "https://storelocator.asda.com/fuel_prices_data.json", //ASDA
        "https://fuelprices.esso.co.uk/latestdata.json", //Esso & Tesco
        "https://jetlocal.co.uk/fuel_prices_data.json", //Jet
        "https://www.morrisons.com/fuel-prices/fuel.json", //Morrisons
        "https://moto-way.com/fuel-price/fuel_prices.json", //Moto
        "https://fuel.motorfuelgroup.com/fuel_prices_data.json", //Motor Fuel Group
        "https://www.rontec-servicestations.co.uk/fuel-prices/data/fuel_prices_data.json", //Rontec
        "https://api.sainsburys.co.uk/v1/exports/latest/fuel_prices_data.json", //Sainsburys
        "https://www.sgnretail.uk/files/data/SGN_daily_fuel_prices.json", //SGN
        "https://www.shell.co.uk/fuel-prices-data.html", //Shell
        "https://www.tesco.com/fuel_prices/fuel_prices_data.json" //Tesco
    )

    private val bpEndpoint = "https://www.bp.com/en_gb/united-kingdom/home/fuelprices/fuel_prices_data.json"
}

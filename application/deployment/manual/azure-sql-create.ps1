$env:RESOURCE_GROUP="rg-container-app-db"
$env:SQL_SERVER_NAME="bookmark-sql-server"
$env:DATABASE_NAME="bookmark-sql-server"
$env:ADMIN_LOGIN="<user>"
$env:ADMIN_PASSWORD="<pwd>>"

az sql server create --resource-group $env:RESOURCE_GROUP --name $env:SQL_SERVER_NAME --admin-user $env:ADMIN_LOGIN --admin-password $env:ADMIN_PASSWORD --location "UK South" --enable-public-network true

az sql db create --resource-group $env:RESOURCE_GROUP --server $env:SQL_SERVER_NAME --name $env:DATABASE_NAME --edition GeneralPurpose --compute-model Serverless --family Gen5 --capacity 1 --auto-pause-delay 60 --min-capacity 0.5 --max-size 1GB

az sql server firewall-rule create --resource-group $env:RESOURCE_GROUP --server $env:SQL_SERVER_NAME --name "AllowAzureServices" --start-ip-address 0.0.0.0 --end-ip-address 0.0.0.0
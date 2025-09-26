import * as pulumi from "@pulumi/pulumi";
import * as azure from "@pulumi/azure-native";
import * as command from "@pulumi/command";

import * as app from "@pulumi/azure-native/app";
import * as containerregistry from "@pulumi/azure-native/containerregistry";
import * as operationalinsights from "@pulumi/azure-native/operationalinsights";
import * as resources from "@pulumi/azure-native/resources";
import * as sql from "@pulumi/azure-native/sql";

const resourceGroupName = "rg-container-app";
const resourceGroup = resources.getResourceGroup({resourceGroupName: resourceGroupName});

const workspace = new operationalinsights.Workspace("bookmarkloganalytics", {
  resourceGroupName: resourceGroupName,
  sku: {
    name: "PerGB2018",
  },
  retentionInDays: 30,
});

const appInsights = new azure.insights.Component("bookmarkappinsights", {
  resourceGroupName: resourceGroupName,
  resourceName: "my-app-insights",
  location: resourceGroup.then(r => r.location),
  kind: "web",
  applicationType: "web",
  workspaceResourceId: workspace.id,
});

const workspaceSharedKeys = operationalinsights.getSharedKeysOutput({
  resourceGroupName: resourceGroupName,
  workspaceName: workspace.name,
});

const managedEnv = new app.ManagedEnvironment("bookmarkenv", {
  resourceGroupName: resourceGroupName,
  appLogsConfiguration: {
    destination: "log-analytics",
    logAnalyticsConfiguration: {
      customerId: workspace.customerId,
      sharedKey: workspaceSharedKeys.apply((r: operationalinsights.GetSharedKeysResult) => r.primarySharedKey!),
    },
  },
});

const registry = new containerregistry.Registry("bookmarkregistry", {
  resourceGroupName: resourceGroupName,
  sku: {
    name: "Basic",
  },
  adminUserEnabled: true,
});

const credentials = containerregistry.listRegistryCredentialsOutput({
  resourceGroupName: resourceGroupName,
  registryName: registry.name,
});

const adminUsername = credentials.apply((c: containerregistry.ListRegistryCredentialsResult) => c.username!);
const adminPassword = credentials.apply((c: containerregistry.ListRegistryCredentialsResult) => c.passwords![0].value!);

const customImage = "application";
const tag = "latest";
const localTag = '0.0.1-SNAPSHOT';

const pushImage = new command.local.Command("push-image", {
  create: pulumi.interpolate`az acr login --name ${registry.name} && docker tag ${customImage}:${localTag} ${registry.loginServer}/${customImage}:${tag} && docker push ${registry.loginServer}/${customImage}:${tag}`,
});

// Database will be created separately via Azure CLI
const sqlServerName = "bookmark-sql-server";
const databaseName = "bookmark-sql-server";
const sqlAdminLogin = process.env.SQL_ADMIN_LOGIN || "sqladmin";
const sqlAdminPassword = process.env.SQL_ADMIN_PASSWORD;

if (!sqlAdminPassword) {
  throw new Error("SQL_ADMIN_PASSWORD environment variable is required");
}

const containerApp = new app.ContainerApp("bookmarkapp", {
  resourceGroupName: resourceGroupName,
  managedEnvironmentId: managedEnv.id,
  configuration: {
    ingress: {
      external: true,
      targetPort: 8080,
    },
    registries: [{
      server: registry.loginServer,
      username: adminUsername,
      passwordSecretRef: "registry-password",
    }],
    secrets: [
      {
        name: "registry-password",
        value: adminPassword,
      },
      {
        name: "sql-password",
        value: sqlAdminPassword,
      }
    ],
  },
  template: {
    containers: [{
      name: `${customImage}-app`,
      image: pulumi.interpolate`${registry.loginServer}/${customImage}:${tag}`,
      env: [
        {name: "APPLICATIONINSIGHTS_CONNECTION_STRING", value: appInsights.connectionString },
        {name: "SPRING_PROFILES_ACTIVE", value: "azure"},
        {name: "SPRING_DATASOURCE_URL", value: `jdbc:sqlserver://${sqlServerName}.database.windows.net:1433;database=${databaseName};encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30;`},
        {name: "SPRING_DATASOURCE_USERNAME", value: sqlAdminLogin},
        {name: "SPRING_DATASOURCE_PASSWORD", secretRef: "sql-password"},
        {name: "SPRING_DATASOURCE_DRIVER_CLASS_NAME", value: "com.mi" +
              "crosoft.sqlserver.jdbc.SQLServerDriver"},
      ],
      resources: {
        cpu: 0.5,
        memory: "1Gi",
      },
    }],

    scale: {
      minReplicas: 1,
      maxReplicas: 2,
    },
  },
});

export const url = pulumi.interpolate`https://${containerApp.configuration.apply((c: any) => c?.ingress?.fqdn)}`;
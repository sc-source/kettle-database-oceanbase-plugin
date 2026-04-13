package org.pentaho.di.plugins.oceanbase;

import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.database.OracleDatabaseMeta;
import org.pentaho.di.core.exception.KettleDatabaseException;
import org.pentaho.di.core.plugins.DatabaseMetaPlugin;

@DatabaseMetaPlugin(
        type = "OCEANBASE_ORACLE",
        typeDescription = "oceanbase oracle mode"
)
public class OceanBaseOracleDatabaseMeta extends OracleDatabaseMeta {
    @Override
    public int getDefaultDatabasePort() {
        if ( getAccessType() == DatabaseMeta.TYPE_ACCESS_NATIVE ) {
            return 2883;
        }
        return -1;
    }
    @Override
    public int[] getAccessTypeList() {
        return new int[] {
                DatabaseMeta.TYPE_ACCESS_NATIVE,
                DatabaseMeta.TYPE_ACCESS_JNDI };
    }

    @Override
    public String getDriverClass() {
        return "com.oceanbase.jdbc.Driver";
    }

    @Override
    public String getURL( String hostname, String port, String databaseName ) throws KettleDatabaseException {
        if ( getAccessType() == DatabaseMeta.TYPE_ACCESS_ODBC ) {
            return "jdbc:odbc:" + databaseName;
        } else if ( getAccessType() == DatabaseMeta.TYPE_ACCESS_NATIVE ) {
            return String.format("jdbc:oceanbase://%s?useUnicode=true&characterEncoding=%s&connectTimeout=30000&rewriteBatchedStatements=true", hostname + ":" + port, "utf8");
        } else {
            // OCI
            // Let's see if we have an database name
            if ( databaseName != null && databaseName.length() > 0 ) {
                // Has the user specified hostname & port number?
                if ( hostname != null && hostname.length() > 0 && port != null && port.length() > 0 ) {
                    // User wants the full url
                    return "jdbc:oracle:oci:@(description=(address=(host=" + hostname + ")(protocol=tcp)(port=" + port
                            + "))(connect_data=(sid=" + databaseName + ")))";
                } else {
                    // User wants the shortcut url
                    return "jdbc:oracle:oci:@" + databaseName;
                }
            } else {
                throw new KettleDatabaseException(
                        "Unable to construct a JDBC URL: at least the database name must be specified" );
            }
        }
    }
    @Override
    public String[] getUsedLibraries() {
        return new String[] { "oceanbase-client-1.1.1.jar", "oceanbase-1.2.1.jar" };
    }
}

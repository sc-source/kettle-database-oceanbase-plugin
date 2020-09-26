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
        return "com.alipay.oceanbase.obproxy.mysql.jdbc.Driver";
    }

    @Override
    public String getURL( String hostname, String port, String databaseName ) throws KettleDatabaseException {
        if ( getAccessType() == DatabaseMeta.TYPE_ACCESS_ODBC ) {
            return "jdbc:odbc:" + databaseName;
        } else if ( getAccessType() == DatabaseMeta.TYPE_ACCESS_NATIVE ) {
            // the database name can be a SID (starting with :) or a Service (starting with /)
            // <host>:<port>/<service>
            // <host>:<port>:<SID>
//            if ( !Utils.isEmpty( databaseName ) && ( databaseName.startsWith( "/" ) || databaseName.startsWith( ":" ) ) ) {
//                return "jdbc:oracle:thin:@" + hostname + ":" + port + databaseName;
//            } else if ( Utils.isEmpty( hostname ) && ( Utils.isEmpty( port ) || port.equals( "-1" ) ) ) {
//                // -1 when file based stored                                                                                                    // connection
//                // support RAC with a self defined URL in databaseName like
//                // (DESCRIPTION = (ADDRESS = (PROTOCOL = TCP)(HOST = host1-vip)(PORT = 1521))(ADDRESS = (PROTOCOL = TCP)(HOST =
//                // host2-vip)(PORT = 1521))(LOAD_BALANCE = yes)(CONNECT_DATA =(SERVER = DEDICATED)(SERVICE_NAME =
//                // db-service)(FAILOVER_MODE =(TYPE = SELECT)(METHOD = BASIC)(RETRIES = 180)(DELAY = 5))))
//                // or
//                // (DESCRIPTION=(ADDRESS_LIST=(ADDRESS=(PROTOCOL=TCP)
//                // (HOST=PRIMARY_NODE_HOSTNAME)(PORT=1521))
//                // (ADDRESS=(PROTOCOL=TCP)(HOST=SECONDARY_NODE_HOSTNAME)(PORT=1521)))
//                // (CONNECT_DATA=(SERVICE_NAME=DATABASE_SERVICENAME)))
//                // or
//                // (DESCRIPTION=(FAILOVER=ON)(ADDRESS_LIST=(LOAD_BALANCE=ON)
//                // (ADDRESS=(PROTOCOL=TCP)(HOST=xxxxx)(PORT=1526))
//                // (ADDRESS=(PROTOCOL=TCP)(HOST=xxxx)(PORT=1526)))(CONNECT_DATA=(SERVICE_NAME=somesid)))
//                return "jdbc:oracle:thin:@" + databaseName;
//            } else {
//                // by default we assume a SID
//                return "jdbc:oracle:thin:@" + hostname + ":" + port + ":" + databaseName;
//            }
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

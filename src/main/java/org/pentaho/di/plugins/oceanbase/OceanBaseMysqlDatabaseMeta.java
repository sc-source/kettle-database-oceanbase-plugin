package org.pentaho.di.plugins.oceanbase;

import org.pentaho.di.core.database.DatabaseMeta;
import org.pentaho.di.core.database.MySQLDatabaseMeta;
import org.pentaho.di.core.plugins.DatabaseMetaPlugin;

@DatabaseMetaPlugin(
        type = "OCEANBASE_MYSQL",
        typeDescription = "oceanbase mysql mode"
)
public class OceanBaseMysqlDatabaseMeta extends MySQLDatabaseMeta {
    @Override
    public int getDefaultDatabasePort() {
        if ( getAccessType() == DatabaseMeta.TYPE_ACCESS_NATIVE ) {
            return 2883;
        }
        return -1;
    }
}

package org.example;

import org.example.dao.DaoException;
import org.example.dao.JdbcServerDao;
import org.example.model.Server;
import org.example.model.ServerQuery;
import org.example.service.ServerService;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcServerDaoTest {
    private Connection anchor;
    private String testSchema;
    private JdbcServerDao dao;
    private ServerService service;

    @BeforeEach
    void init() throws Exception {
        // Каждый тест получает независимую БД. Рабочий PostgreSQL не затрагивается.
        String pgUrl=System.getenv("CRUD_TEST_DB_URL");
        String url=pgUrl==null ? "jdbc:h2:mem:"+UUID.randomUUID()+";MODE=PostgreSQL" : pgUrl;
        String user=pgUrl==null ? "sa" : System.getenv().getOrDefault("CRUD_TEST_DB_USER","crud_user");
        String password=pgUrl==null ? "" : System.getenv().getOrDefault("CRUD_TEST_DB_PASSWORD","crud_password");
        anchor=DriverManager.getConnection(url,user,password);
        String schema=Files.readString(Path.of("schema.sql"));
        if(pgUrl!=null) {
            testSchema="crud_test_"+UUID.randomUUID().toString().replace("-","");
            try(Statement st=anchor.createStatement()){st.execute("CREATE SCHEMA "+testSchema);}
            anchor.setSchema(testSchema);
        } else {
            schema=schema.replace("TIMESTAMPTZ","TIMESTAMP WITH TIME ZONE");
        }
        try(Statement st=anchor.createStatement()){st.execute(schema);}
        dao=new JdbcServerDao(() -> {
            Connection connection=DriverManager.getConnection(url,user,password);
            if(testSchema!=null) {
                try {connection.setSchema(testSchema);}
                catch(SQLException e) {connection.close();throw e;}
            }
            return connection;
        });
        service=new ServerService(dao);
    }
    @AfterEach void close() throws SQLException {
        if(anchor!=null) {
            try {
                if(testSchema!=null) {
                    try(Statement st=anchor.createStatement()){st.execute("DROP SCHEMA "+testSchema+" CASCADE");}
                }
            } finally {anchor.close();}
        }
    }

    private Server server(String name,String country,Server.ServerStatus status,int ram){
        Instant created=Instant.parse("2025-01-01T00:00:00Z");
        return new Server(UUID.randomUUID(),created,"192.0.2.1",null,name,"Test server",country,
                "Test provider",4,ram,50,new BigDecimal("7.50"),status,created);
    }
    private ServerQuery filter(String name,String country,Server.ServerStatus status,ServerQuery.Sort sort,boolean desc){
        return new ServerQuery(name,country,status,sort,desc);
    }
    private ServerQuery all(){return filter(null,null,null,ServerQuery.Sort.NAME,false);}

    @Test void createReadUpdateDelete() {
        Server original=server("Riga-01","LV",Server.ServerStatus.ONLINE,2048);
        service.create(original);
        assertEquals(1,dao.findAll().size());
        Server actual=service.find(original.getId()).orElseThrow();
        assertEquals(original.getId(),actual.getId());
        assertEquals(original.getName(),actual.getName());
        assertEquals(original.getIpv4Address(),actual.getIpv4Address());
        assertNull(actual.getIpv6Address());
        assertEquals(original.getDescription(),actual.getDescription());
        assertEquals(original.getCountry(),actual.getCountry());
        assertEquals(original.getProvider(),actual.getProvider());
        assertEquals(original.getCpuCores(),actual.getCpuCores());
        assertEquals(original.getRamMb(),actual.getRamMb());
        assertEquals(original.getDiskGb(),actual.getDiskGb());
        assertEquals(original.getMonthlyCost(),actual.getMonthlyCost());
        assertEquals(original.getStatus(),actual.getStatus());
        assertEquals(original.getCreatedAt(),actual.getCreatedAt());
        assertEquals(original.getUpdatedAt(),actual.getUpdatedAt());
        actual.setName("Riga-02"); actual.setCpuCores(8); actual.setRamMb(8192);
        actual.setIpv6Address("2001:db8::1"); actual.setStatus(Server.ServerStatus.OFFLINE);
        assertTrue(service.update(actual));
        Server updated=service.find(actual.getId()).orElseThrow();
        assertEquals("Riga-02",updated.getName()); assertEquals(8,updated.getCpuCores());
        assertEquals(8192,updated.getRamMb()); assertEquals("2001:db8::1",updated.getIpv6Address());
        assertEquals(Server.ServerStatus.OFFLINE,updated.getStatus());
        assertEquals(original.getCreatedAt(),updated.getCreatedAt());
        assertTrue(updated.getUpdatedAt().isAfter(original.getUpdatedAt()));
        assertTrue(service.delete(updated.getId()));
        assertTrue(service.find(updated.getId()).isEmpty());
        assertFalse(service.delete(updated.getId()));
        assertFalse(service.update(updated));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test void searchIsCaseInsensitiveAndTreatsWildcardsLiterally() {
        dao.create(server("Riga-01","LV",Server.ServerStatus.ONLINE,2048));
        dao.create(server("RIGA_02","LV",Server.ServerStatus.OFFLINE,4096));
        dao.create(server("Riga%03","FI",Server.ServerStatus.ONLINE,1024));
        dao.create(server("Helsinki","FI",Server.ServerStatus.UNKNOWN,8192));
        assertEquals(3,dao.findByName("riga").size());
        assertEquals(1,dao.findByName("_").size());
        assertEquals(1,dao.findByName("%").size());
        assertEquals(4,dao.findByName("").size());
        assertTrue(dao.findByName("' OR 1=1 --").isEmpty());
        assertTrue(dao.findByName("missing").isEmpty());
    }

    @Test void filtersCombineAndPagesSortConsistently() {
        dao.create(server("Riga-01","LV",Server.ServerStatus.ONLINE,2048));
        dao.create(server("Riga-02","LV",Server.ServerStatus.ONLINE,4096));
        dao.create(server("Riga-03","LV",Server.ServerStatus.OFFLINE,1024));
        dao.create(server("Riga-FI","FI",Server.ServerStatus.ONLINE,8192));
        ServerQuery query=filter("riga","lv",Server.ServerStatus.ONLINE,ServerQuery.Sort.RAM,true);
        ServerService.Page first=service.search(query,1,1);
        assertEquals(2,first.totalRecords());assertEquals(2,first.totalPages());
        assertEquals("Riga-02",first.servers().getFirst().getName());
        ServerService.Page second=service.search(query,2,1);
        assertEquals("Riga-01",second.servers().getFirst().getName());
        assertEquals(2,service.search(query,99,1).number());
        assertEquals(0,service.search(filter("missing","",null,ServerQuery.Sort.NAME,false),4,10).totalRecords());
        assertEquals(4,service.search(all(),1,10).servers().size());
        assertEquals(1,service.search(filter("", "",Server.ServerStatus.OFFLINE,ServerQuery.Sort.NAME,false),1,10).totalRecords());
        assertEquals(1,service.search(filter("", "FI",null,ServerQuery.Sort.NAME,false),1,10).totalRecords());
    }

    @Test void rejectsInvalidPaging() {
        assertThrows(IllegalArgumentException.class,()->service.search(all(),0,10));
        assertThrows(IllegalArgumentException.class,()->service.search(all(),1,0));
        assertThrows(IllegalArgumentException.class,()->service.search(all(),1,101));
        assertThrows(IllegalArgumentException.class,()->dao.findPage(all(),0,0));
        assertThrows(IllegalArgumentException.class,()->dao.findPage(all(),1,-1));
    }

    @Test void translatesSqlExceptions() {
        JdbcServerDao broken=new JdbcServerDao(()->{throw new SQLException("offline");});
        Server input=server("Test","LV",Server.ServerStatus.ONLINE,1024);
        assertInstanceOf(SQLException.class,assertThrows(DaoException.class,()->broken.create(input)).getCause());
        assertThrows(DaoException.class,broken::findAll);
        assertThrows(DaoException.class,()->broken.findByID(input.getId()));
        assertThrows(DaoException.class,()->broken.update(input));
        assertThrows(DaoException.class,()->broken.delete(input.getId()));
        assertThrows(DaoException.class,()->broken.findByName("Test"));
        assertThrows(DaoException.class,()->broken.count(all()));
    }

    @Test void duplicateIdIsReportedAndOriginalStays() {
        Server input=server("Test","LV",Server.ServerStatus.ONLINE,1024);
        dao.create(input);
        assertThrows(DaoException.class,()->dao.create(input));
        assertEquals(1,dao.count(all()));
    }
}

package com.bwgjoseph.springbootdebeziummongodbes;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

public abstract class AbstractBaseIntegrationTest {


	protected
    static DebeziumMongoContainer mongoDBContainer = new DebeziumMongoContainer();

    
    static {
        mongoDBContainer.start();
    }


    @DynamicPropertySource
    static void containersProperties(DynamicPropertyRegistry registry) {
    	String mongoUri = mongoDBContainer.getInternalReplicaSetUrl() ;
//    			+ "?authSource=admin&replicaSet=docker-rs";
    	
        String dbzFile = System.getProperty("user.home") + "/" + mongoDBContainer.getContainerId() + "_dbz_offsets.dat";
    	
        registry.add("spring.data.mongodb.uri", () -> mongoUri);
        registry.add("dbz.offset.file", () -> dbzFile);
    }
}

//@Container
//protected static MongoDBContainer mongoDBContainer = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));
////.withReplicaSet();
//

//private static void initReplicaSet() {
//  try {
//      String host = "host.testcontainers.internal";
//      Integer port = mongoDBContainer.getFirstMappedPort();
//
//      String config = String.format("""
//          rs.initiate({
//            _id: "rs0",
//            members: [{ _id: 0, host: "%s:%d" }]
//          })
//          """, host, port);
//
//      mongoDBContainer.execInContainer("mongosh", "--eval", config);
//
//      // Wait until PRIMARY
//      for (int i = 0; i < 30; i++) {
//          var result = mongoDBContainer.execInContainer(
//                  "mongosh",
//                  "--quiet",
//                  "--eval",
//                  "rs.isMaster().ismaster"
//          );
//
//          if ("true".equals(result.getStdout().trim())) {
//              return;
//          }
//          Thread.sleep(1000);
//      }
//
//      throw new IllegalStateException("Replica set not ready");
//
//  } catch (Exception e) {
//      throw new RuntimeException(e);
//  }
//}
package com.bwgjoseph.springbootdebeziummongodbes;

import org.testcontainers.utility.DockerImageName;

import com.github.dockerjava.api.command.InspectContainerResponse;

import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;

public class DebeziumMongoContainer extends MongoDBContainer {

    private static final Network NETWORK = Network.newNetwork();
    private static final String REPLICA_SET_NAME = "docker-rs";

    public DebeziumMongoContainer() {
        super(DockerImageName.parse("mongo:7.0"));
		withCreateContainerCmdModifier(cmd -> cmd.getHostConfig()
				.withPortBindings(new com.github.dockerjava.api.model.PortBinding(
						com.github.dockerjava.api.model.Ports.Binding.bindPort(27017), // <-- fixed host port
						new com.github.dockerjava.api.model.ExposedPort(27017) // <-- container port
				)));
        withNetwork(NETWORK);
        withNetworkAliases("sbd-mongo-test");   // stable hostname inside Docker
        withCommand("--replSet", REPLICA_SET_NAME, "--bind_ip_all");
        withExposedPorts(27017);
        waitingFor(Wait.forLogMessage("(?i).*waiting for connections.*", 1));
    }

    @Override
    protected void containerIsStarted(InspectContainerResponse containerInfo, boolean reused) {
        initReplicaSet();
    }

    private void initReplicaSet() {
        try {
            // Wait for mongod to really start
        	waitForMongo();
        	
//        	Integer mappedPort = getMappedPort(27017);
        	String hostAddress = "sbd-mongo-test:" + 27017;
        	
        	String rsInitiate = "rs.initiate({ _id: \"%s\", members: [{ _id: 0, host: \"%s\", priority: 2 }]})".formatted(REPLICA_SET_NAME, hostAddress);
        	
            System.out.println(rsInitiate);

            var result = execInContainer("mongosh", "--eval", rsInitiate);
            
            System.out.println(result.getStdout());
            
//            waitForPrimary();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    private void waitForMongo() throws Exception {
        for (int i = 0; i < 30; i++) {
            var result = execInContainer(
                "mongosh",
                "--quiet",
                "--eval",
                "db.runCommand({ ping: 1 }).ok"
            );

            if ("1".equals(result.getStdout().trim())) {
                return;
            }
            Thread.sleep(1000);
            System.out.println("waiting for mongo docker...");
        }
        throw new IllegalStateException("Mongo not ready");
    }

    private void waitForPrimary() throws Exception {
        for (int i = 0; i < 60; i++) {
            var result = execInContainer(
                    "mongosh",
                    "--quiet",
                    "--eval",
                    "rs.isMaster().ismaster"
            );

            if ("true".equals(result.getStdout().trim())) {
                return;
            }
            Thread.sleep(1000);
            System.out.println("waiting for primary replica set...");
        }
        throw new IllegalStateException("Replica set never became PRIMARY");
    }

    /**
     * This is the key: return a connection string that uses the SAME hostname
     * MongoDB advertises internally ("mongo").
     */
    public String getInternalReplicaSetUrl() {
        return "mongodb://localhost:%s/test?replicaSet=%s".formatted(getMappedPort(27017), REPLICA_SET_NAME);
    }
}


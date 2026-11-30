CREATE KEYSPACE IF NOT EXISTS bank
WITH replication = {'class': 'NetworkTopologyStrategy', 'dc1': 2};

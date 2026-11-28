-- Applied only by the explicit public-demo profile, never by the local installation.
CREATE TABLE public_demo_installation (
 id integer PRIMARY KEY CHECK(id=1),
 deployment_id uuid NOT NULL UNIQUE,
 created_at timestamp with time zone NOT NULL
);

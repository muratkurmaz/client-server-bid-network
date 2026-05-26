# Bid Network Protocol

The client and server communicate over TCP using Java `DataInputStream` and `DataOutputStream` UTF messages.

## Default Connection

```text
Host: localhost
Port: 6001
```

## Commands

### `show`

Displays all auction items and their current highest bids.

Request:

```text
show
```

Possible response:

```text
laptop               : 120.5 : 127.0.0.1
phone                : 75.0 : <no bids>
```

### `item <item-name>`

Adds a new item to the auction.

Request:

```text
item laptop
```

Responses:

```text
Success.
Failure.
```

`Failure.` is returned if the item already exists or if the command is malformed.

### `bid <item-name> <amount>`

Submits a bid for an existing item.

Request:

```text
bid laptop 120.50
```

Responses:

```text
Accepted.
Rejected.
Failure.
```

- `Accepted.` means the bid was higher than the current highest bid.
- `Rejected.` means the item exists, but the bid was not high enough.
- `Failure.` means the item does not exist or the command is malformed.

### `quit`

Requests server shutdown.

Request:

```text
quit
```

Response:

```text
Server Shutdown!
```

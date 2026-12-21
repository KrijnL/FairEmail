package eu.faircode.email;

import android.content.Context;

import java.util.List;

// Run inside the setup transaction. A mailbox can exist on two providers during migration.
final class TideAccounts {
    static EntityAccount match(Context context, List<EntityAccount> accounts,
                               EmailProvider.Server inbound, int encryption, int authType) {
        EntityAccount match = null;
        for (EntityAccount account : accounts) {
            if (!inbound.host.equalsIgnoreCase(account.host))
                continue;
            if (match != null || account.insecure || account.encryption != encryption ||
                    account.port != inbound.port || account.auth_type != authType)
                throw new IllegalArgumentException(context.getString(R.string.tide_update_manual));
            match = account;
        }
        return match;
    }

    static void updateIdentities(Context context, DB db, EntityAccount account,
                                 EmailProvider.Server smtp, int encryption,
                                 String credential, boolean catchAll) {
        boolean matched = false;
        for (EntityIdentity identity : db.identity().getIdentities(account.id)) {
            if (!smtp.host.equalsIgnoreCase(identity.host) ||
                    !account.user.equalsIgnoreCase(identity.user) || identity.insecure ||
                    identity.port != smtp.port || identity.encryption != encryption ||
                    !account.auth_type.equals(identity.auth_type))
                continue;
            identity.password = credential;
            if (account.user.equalsIgnoreCase(identity.email)) {
                matched = true;
                if (catchAll) {
                    identity.sender_extra = true;
                    identity.sender_extra_regex = ".*";
                }
            }
            db.identity().updateIdentity(identity);
        }
        if (!matched)
            throw new IllegalArgumentException(context.getString(R.string.tide_update_manual));
    }
}

package eu.faircode.email;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.mail.Address;
import javax.mail.internet.InternetAddress;

// Run inside the setup transaction. A mailbox can exist on two providers during migration.
final class TideAccounts {
    private static final int MAX_ALIASES = 12;

    // Aliases of a catch-all identity, most recently used first: sent from, then received on
    static List<String> aliases(DB db, long id) {
        Set<String> result = new LinkedHashSet<>();
        EntityIdentity identity = db.identity().getIdentity(id);
        int at = (identity == null ? -1 : identity.email.indexOf('@'));
        if (at < 0)
            return new ArrayList<>();

        String domain = identity.email.substring(at).toLowerCase(Locale.ROOT);
        for (String extra : db.message().getAliasesSent(id))
            if (!extra.contains(","))
                result.add(extra.toLowerCase(Locale.ROOT));
        for (String json : db.message().getAliasesReceived(identity.account, "%" + domain + "%")) {
            Address[] recipients = DB.Converters.decodeAddresses(json);
            if (recipients != null)
                for (Address recipient : recipients) {
                    String email = ((InternetAddress) recipient).getAddress();
                    if (email != null && email.toLowerCase(Locale.ROOT).endsWith(domain) &&
                            !email.equalsIgnoreCase(identity.email))
                        result.add(email.substring(0, email.length() - domain.length()).toLowerCase(Locale.ROOT));
                }
        }

        List<String> list = new ArrayList<>(result);
        return list.subList(0, Math.min(MAX_ALIASES, list.size()));
    }

    // True when the replied-to message arrived on an alias only, so replying from the primary address would reveal it
    static boolean revealsPrimary(DB db, EntityMessage draft, EntityIdentity identity) {
        boolean alias = false;
        for (EntityMessage ref : db.message().getMessagesByMsgId(draft.account, draft.inreplyto)) {
            List<Address> recipients = new ArrayList<>();
            for (Address[] addresses : new Address[][]{ref.to, ref.cc, ref.bcc})
                if (addresses != null)
                    Collections.addAll(recipients, addresses);
            for (Address recipient : recipients)
                if (identity.sameAddress(recipient))
                    return false;
                else if (identity.similarAddress(recipient))
                    alias = true;
        }
        return alias;
    }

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

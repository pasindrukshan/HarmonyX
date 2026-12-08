package com.harmonyx.config;

import com.harmonyx.catalog.ArtistProfile;
import com.harmonyx.catalog.ArtistProfileRepository;
import com.harmonyx.catalog.Song;
import com.harmonyx.catalog.SongRepository;
import com.harmonyx.catalog.SongStatus;
import com.harmonyx.catalog.Tag;
import com.harmonyx.catalog.TagRepository;
import com.harmonyx.catalog.TagType;
import com.harmonyx.catalog.VerificationStatus;
import com.harmonyx.common.AccountStatus;
import com.harmonyx.common.Role;
import com.harmonyx.review.ReviewStatus;
import com.harmonyx.review.SongReview;
import com.harmonyx.review.SongReviewRepository;
import com.harmonyx.user.User;
import com.harmonyx.user.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * First-run demo data so the app isn't an empty shell: one admin login, two
 * verified artists, and a handful of approved songs (with cover art shipped
 * under static/images/covers) to browse/recommend/play with.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final SongRepository songRepository;
    private final SongReviewRepository songReviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        userRepository.save(User.builder()
                .fullName("HarmonyX Admin")
                .email("admin@harmonyx.local")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .build());

        User artistUser = userRepository.save(User.builder()
                .fullName("The Weeknd")
                .email("weeknd@harmonyx.local")
                .password(passwordEncoder.encode("Artist@123"))
                .role(Role.ARTIST)
                .status(AccountStatus.ACTIVE)
                .build());

        User secondArtistUser = userRepository.save(User.builder()
                .fullName("Don Toliver")
                .email("toliver@harmonyx.local")
                .password(passwordEncoder.encode("Artist@123"))
                .role(Role.ARTIST)
                .status(AccountStatus.ACTIVE)
                .build());

        User thirdArtistUser = userRepository.save(User.builder()
                .fullName("The Neighbourhood")
                .email("neighbourhood@harmonyx.local")
                .password(passwordEncoder .encode("Artist@123"))
                .role(Role.ARTIST)
                .status(AccountStatus.ACTIVE)
                .build());

        User forthArtistUser = userRepository.save(User.builder()
                .fullName("Lana Del Ray")
                .email("lana@harmonyx.local")
                .password(passwordEncoder .encode("Artist@123"))
                .role(Role.ARTIST)
                .status(AccountStatus.ACTIVE)
                .build());

        User fifthArtistUser = userRepository.save(User.builder()
                .fullName("Tory Lanez")
                .email("tory@harmonyx.local")
                .password(passwordEncoder .encode("Artist@123"))
                .role(Role.ARTIST)
                .status(AccountStatus.ACTIVE)
                .build());

        userRepository.save(User.builder()
                .fullName("Review Manager")
                .email("reviews@harmonyx.local")
                .password(passwordEncoder.encode("Review@123"))
                .role(Role.REVIEW_MANAGER)
                .status(AccountStatus.ACTIVE)
                .build());

        User listenerUser = userRepository.save(User.builder()
                .fullName("Test Listener")
                .email("listener@harmonyx.local")
                .password(passwordEncoder.encode("Listener@123"))
                .role(Role.LISTENER)
                .status(AccountStatus.ACTIVE)
                .build());

        Tag pop = tagRepository.save(Tag.builder().name("Pop").type(TagType.GENRE).build());
        Tag electronic = tagRepository.save(Tag.builder().name("Electronic").type(TagType.GENRE).build());
        Tag acoustic = tagRepository.save(Tag.builder().name("Acoustic").type(TagType.GENRE).build());
        Tag chill = tagRepository.save(Tag.builder().name("Chill").type(TagType.MOOD).build());
        Tag energetic = tagRepository.save(Tag.builder().name("Energetic").type(TagType.MOOD).build());
        Tag hiphop = tagRepository.save(Tag.builder().name("Hip-Hop").type(TagType.GENRE).build());
        Tag romantic = tagRepository.save(Tag.builder().name("Romantic").type(TagType.GENRE).build());

        ArtistProfile weeknd = artistProfileRepository.save(ArtistProfile.builder()
                .user(artistUser)
                .stageName("The Weeknd")
                .bio("Independent artist blending pop and lo-fi.")
                .verificationStatus(VerificationStatus.VERIFIED)
                .build());

        ArtistProfile toliver = artistProfileRepository.save(ArtistProfile.builder()
                .user(secondArtistUser)
                .stageName("Don Toliver")
                .bio("Electronic producer exploring neon-lit soundscapes.")
                .verificationStatus(VerificationStatus.VERIFIED)
                .build());

        ArtistProfile theneighbourhood = artistProfileRepository.save(ArtistProfile.builder()
                .user(thirdArtistUser)
                .stageName("The Neighbourhood")
                .bio("Your favourite music band")
                .verificationStatus(VerificationStatus.VERIFIED)
                .build());

        ArtistProfile lanadelray = artistProfileRepository.save(ArtistProfile.builder()
                .user(forthArtistUser)
                .stageName("Lana Del Ray")
                .bio("Independent artist blending pop and romantic")
                .verificationStatus(VerificationStatus.VERIFIED)
                .build());

        ArtistProfile torylanez = artistProfileRepository.save(ArtistProfile.builder()
                .user(fifthArtistUser)
                .stageName("Tory Lanez")
                .bio("Independent artist blending pop and romantic")
                .verificationStatus(VerificationStatus.VERIFIED)
                .build());

        Song midnightSkyline = songRepository.save(Song.builder()
                .artist(weeknd).title("Blinding Lights").language("English")
                .coverImageUrl("/images/covers/theweeknd-afterhours.png")
                .audioFileUrl("/audio/theweeknd-blindinglights2.mp3")
                .lyrics("""
                        [00:14.18] Yeah
                        [00:17.66]\s
                        [00:27.36] I've been tryna call
                        [00:30.25] I've been on my own for long enough
                        [00:33.03] Maybe you can show me how to love, maybe
                        [00:38.54] I'm going through withdrawals
                        [00:41.30] You don't even have to do too much
                        [00:44.28] You can turn me on with just a touch, baby
                        [00:50.04] I look around and
                        [00:51.19] Sin City's cold and empty (oh)
                        [00:54.13] No one's around to judge me (oh)
                        [00:56.88] I can't see clearly when you're gone
                        [01:00.81] I said, ooh, I'm blinded by the lights
                        [01:06.97] No, I can't sleep until I feel your touch
                        [01:12.25] I said, ooh, I'm drowning in the night
                        [01:18.26] Oh, when I'm like this, you're the one I trust
                        [01:22.92] (Hey, hey, hey)
                        [01:25.91]\s
                        [01:34.75] I'm running out of time
                        [01:37.43] 'Cause I can see the sun light up the sky
                        [01:40.32] So I hit the road in overdrive, baby, oh
                        [01:47.14] The city's cold and empty (oh)
                        [01:50.20] No one's around to judge me (oh)
                        [01:52.80] I can't see clearly when you're gone
                        [01:56.81] I said, ooh, I'm blinded by the lights
                        [02:03.12] No, I can't sleep until I feel your touch
                        [02:08.33] I said, ooh, I'm drowning in the night
                        [02:14.40] Oh, when I'm like this, you're the one I trust
                        [02:19.88] I'm just walking by to let you know (by to let you know)
                        [02:23.07] I can never say it on the phone (say it on the phone)
                        [02:25.95] Will never let you go this time (ooh)
                        [02:31.30] I said, ooh, I'm blinded by the lights
                        [02:36.93] No, I can't sleep until I feel your touch
                        [02:41.44] (Hey, hey, hey)
                        [02:44.50]\s
                        [02:52.36] (Hey, hey, hey)
                        [02:55.96]\s
                        [03:04.49] I said, ooh, I'm blinded by the lights
                        [03:10.78] No, I can't sleep until I feel your touch
                        [03:14.50]\s""")
                .tags(Set.of(pop, chill)).status(SongStatus.APPROVED).playCount(42)
                .build());

        Song goldenHour = songRepository.save(Song.builder()
                .artist(weeknd).title("Starboy").language("English")
                .coverImageUrl("/images/covers/theweeknd-starboy.png")
                .audioFileUrl("/audio/starboy.mp3")
                .lyrics("""
                        [00:16.15] I'm tryna put you in the worst mood, ah
                        [00:18.58] P1 cleaner than your church shoes, ah
                        [00:21.02] Milli' point two just to hurt you, ah
                        [00:23.52] All red Lamb' just to tease you, ah
                        [00:26.13] None of these toys on lease too, ah
                        [00:28.78] Made your whole year in a week too, yeah
                        [00:31.43] Main bitch outta your league too, ah
                        [00:33.90] Side bitch out of your league too, ah
                        [00:36.82] House so empty, need a centerpiece
                        [00:39.13] 20 racks a table, cut from ebony
                        [00:41.88] Cut that ivory into skinny pieces
                        [00:44.07] Then she clean it with her face, man, I love my baby, ah
                        [00:47.05] You talking money, need a hearing aid
                        [00:49.69] You talking 'bout me, I don't see the shade
                        [00:52.13] Switch up my style, I take any lane
                        [00:54.47] I switch up my cup, I kill any pain
                        [00:57.54]\s
                        [01:00.86] Look what you've done
                        [01:03.69]\s
                        [01:05.85] I'm a motherfucking starboy
                        [01:08.86]\s
                        [01:11.23] Look what you've done
                        [01:13.69]\s
                        [01:16.15] I'm a motherfucking starboy
                        [01:17.84] Every day a nigga try to test me, ah
                        [01:20.31] Every day a nigga try to end me, ah
                        [01:22.96] Pull off in that Roadster SV, ah
                        [01:25.57] Pockets overweight, getting hefty, ah
                        [01:28.11] Coming for the king, that's a far cry, I
                        [01:30.88] I come alive in the fall time, I
                        [01:33.45] The competition, I don't really listen
                        [01:35.61] I'm in the blue Mulsanne bumping New Edition
                        [01:38.73] House so empty, need a centerpiece
                        [01:41.21] 20 racks a table, cut from ebony
                        [01:43.87] Cut that ivory into skinny pieces
                        [01:46.09] Then she clean it with her face, man, I love my baby, ah
                        [01:49.09] You talking money, need a hearing aid
                        [01:51.69] You talking 'bout me, I don't see the shade
                        [01:54.22] Switch up my style, I take any lane
                        [01:56.43] I switch up my cup, I kill any pain
                        [02:00.12]\s
                        [02:02.88] Look what you've done
                        [02:05.67]\s
                        [02:07.85] I'm a motherfucking starboy
                        [02:10.60]\s
                        [02:13.14] Look what you've done
                        [02:15.70]\s
                        [02:17.90] I'm a motherfucking starboy
                        [02:20.29] Let a nigga brag Pitt
                        [02:21.92] Legend of the fall, took the year like a bandit
                        [02:24.48] Bought mama a crib and a brand-new wagon
                        [02:26.85] Now she hit the grocery shop looking lavish
                        [02:29.62] Star Trek roof in that Wraith of Khan
                        [02:32.01] Girls get loose when they hear this song
                        [02:34.73] A hundred on the dash, get me close to God
                        [02:37.00] We don't pray for love, we just pray for cars
                        [02:40.57] House so empty, need a centerpiece
                        [02:43.05] 20 racks a table, cut from ebony
                        [02:45.84] Cut that ivory into skinny pieces
                        [02:47.81] Then she clean it with her face, man, I love my baby, ah
                        [02:50.95] You talking money, need a hearing aid
                        [02:53.40] You talking 'bout me, I don't see the shade
                        [02:56.18] Switch up my style, I take any lane
                        [02:58.46] I switch up my cup, I kill any pain
                        [03:01.78]\s
                        [03:04.78] Look what you've done
                        [03:07.40]\s
                        [03:09.84] I'm a motherfucking starboy
                        [03:12.72]\s
                        [03:15.18] Look what you've done
                        [03:17.52]\s
                        [03:20.02] I'm a motherfucking starboy
                        [03:22.79]\s
                        [03:25.45] Look what you've done
                        [03:28.07]\s
                        [03:30.56] I'm a motherfucking starboy
                        [03:33.68]\s
                        [03:35.81] Look what you've done
                        [03:38.50]\s
                        [03:40.75] I'm a motherfucking starboy
                        [03:41.58]\s""")
                .tags(Set.of(pop)).status(SongStatus.APPROVED).playCount(17)
                .build());

        songRepository.save(Song.builder()
                .artist(weeknd).title("Wicked Games").language("English")
                .coverImageUrl("/images/covers/theweeknd-trilogy.png")
                .audioFileUrl("/audio/wickedgames.mp3")
                .lyrics("""
                        [00:07.92] Woah, woah, ayy
                        [00:18.22] I left my girl back home
                        [00:22.48] I don't love her no more
                        [00:26.58] And she'll never fucking know that
                        [00:30.60] These fucking eyes that I'm staring at
                        [00:35.00] Let me see that ass
                        [00:39.46] Look at all this cash
                        [00:43.63] And I emptied out my cards too
                        [00:47.86] Now I'm fucking leaning on that
                        [00:50.92] Bring your love, baby, I could bring my shame
                        [00:55.05] Bring the drugs, baby, I could bring my pain
                        [01:00.05] I got my heart right here
                        [01:04.58] I got my scars right here
                        [01:07.87] Bring the cups, baby, I could bring the drank
                        [01:12.16] Bring your body, baby, I could bring you fame
                        [01:16.98] And that's my muhfuckin' words too
                        [01:21.26] Just let me muhfuckin' love you
                        [01:24.72] Listen, ma, I'll give you all I got
                        [01:27.61] Get me off of this
                        [01:29.85] I need confidence in myself (yeah-yeah-yeah, oh, yeah, oh-oh)
                        [01:41.54] Listen, ma, I'll give you all of me
                        [01:44.58] Give me all of it
                        [01:46.95] I need all of it to myself (woah-oh-oh)
                        [01:56.39] So tell me you love me
                        [01:59.62] (Only for tonight)
                        [02:03.58] (Only for the night)
                        [02:05.03] Even though you don't love me (oh-oh, oh-oh)
                        [02:13.18] Just tell me you love me
                        [02:16.16] (I'll give you what I need) (oh-oh, yeah)
                        [02:20.44] (I'll give you all of me)
                        [02:21.47] Even though you don't love me (oh-oh) (yeah, yeah) (oh-oh) (yeah, yeah)
                        [02:33.07] Let me see you dance
                        [02:37.05] I love to watch you dance
                        [02:41.56] Take you down another level
                        [02:45.66] And get you dancing with the devil
                        [02:49.75] Take a shot of this but I'm warning you
                        [02:58.16] I'm on that shit that you can't smell, baby
                        [03:02.72] So, put down your perfume
                        [03:05.49] Bring your love, baby, I could bring my shame
                        [03:09.83] Bring the drugs, baby, I could bring my pain
                        [03:14.25] Oh, I got my heart right here
                        [03:18.54] Oh, I got my scars right here
                        [03:22.88] Bring the cups, baby, I could bring the drank
                        [03:26.93] Bring your body, baby, I could bring you fame
                        [03:32.02] And that's my muhfuckin' words too, ayy
                        [03:36.04] So let me muhfuckin' love you
                        [03:39.40] Listen, ma, I'll give you all I got
                        [03:42.58] Get me off of this (off of this)
                        [03:44.77] I need confidence (confidence) in myself (oh-oh-oh-ayy, ayy, ayy)
                        [03:56.32] Listen, ma, I'll give you all of me (ooh)
                        [03:59.43] Give me all of it
                        [04:01.62] I need all of it to myself (I need all of it)
                        [04:09.71] So tell me you love me, yeah
                        [04:14.29] (Only for tonight) (oh)
                        [04:18.01] (Only for the night)
                        [04:19.34] Even though you don't love me, yeah (oh-oh, oh-oh)
                        [04:27.97] Just tell me you love me
                        [04:30.85] (I'll give you what I need) (oh-oh)
                        [04:34.92] (I'll give you all of me)
                        [04:36.32] Even though you don't love me (oh, yeah) (oh-oh, oh-oh) (oh-oh)
                        [04:46.29]\s
                        """)
                .tags(Set.of(acoustic, chill)).status(SongStatus.APPROVED).playCount(9)
                .build());

        Song neonDrift = songRepository.save(Song.builder()
                .artist(toliver).title("E85").language("English")
                .coverImageUrl("/images/covers/dontoliver-octane.png")
                .audioFileUrl("/audio/E85.mp3")
                .lyrics("""
                        [00:00.03] (I love, I lo-)
                        [00:02.70] (I've been tryin', tryin', tryin', tryin')
                        [00:10.02] (I've been cryin', cryin', cry-)
                        [00:18.13] On the highway and I'm thinkin' that I love her
                        [00:21.84] On the highway and I'm thinkin' there ain't no rubber
                        [00:25.44] On the highway with my significant lover (I lo-)
                        [00:31.81] I've been tryin', tryin', tryin'
                        [00:35.66] High octane, one pill for your consumption, nigga
                        [00:39.19] One tank for the main niggas (I've been cryin', cryin', cry-)
                        [00:41.66] It's lit, yeah
                        [00:47.39] On the highway and I'm thinkin' that I love her
                        [00:50.97] On the highway and I'm thinkin' there ain't no rubber
                        [00:54.65] On the highway with my significant lover (it go)
                        [01:00.68] (It go, it go)
                        [01:05.54] You been runnin' the summer, you got a brand-new Hummer
                        [01:09.32] We laugh all day like Dumber and Dumber
                        [01:13.02] I'm 'bout to shoot my shot, she lovin' my jumper
                        [01:16.58] My favorite outfit is her see-through romper
                        [01:20.17] Don't worry, I got you, I promise I won't hurt her
                        [01:23.74] She talk like a snappin' turtle, shе squirt like that shit fertile
                        [01:27.46] Got drink in my cup, on Kirko, shе move that ass in circles
                        [01:31.15] Not sippin' on green, it's purple, we said that shit never hurt though
                        [01:36.74] I just hope you down for me (I've been tryin', tryin')
                        [01:40.20] 'Cause this shit what it supposed to be (I lo-)
                        [01:45.36] On the highway and I'm thinkin' that I love her
                        [01:49.01] On the highway and I'm thinkin' there ain't no rubber
                        [01:52.67] On the highway with my significant lover (it go)
                        [01:58.83] (It go, it go)
                        [02:03.68] You been runnin' the summer, you got a brand-new Hummer
                        [02:07.51] We laugh all day like Dumber and Dumber
                        [02:11.14] I'm 'bout to shoot my shot, she lovin' my jumper
                        [02:14.72] My favorite outfit is her see-through romper (I lo-)
                        [02:21.51] I've been tryin', tryin', tryin', tryin'
                        [02:28.77] I've been cryin', cryin', cry-
                        [02:32.26]\s""")
                .tags(Set.of(electronic, hiphop)).status(SongStatus.APPROVED).playCount(31)
                .build());

        songRepository.save(Song.builder()
                .artist(toliver).title("Private Landing").language("English")
                .coverImageUrl("/images/covers/dontoliver-lovesick.jpg")
                .audioFileUrl("/audio/privatelanding.mp3")
                .lyrics("""
                        [00:01.84] I'm feelin' stuck (feelin' stuck)
                        [00:03.60] I'm off a bean (yeah), like, what the fuck? (What the fuck?)
                        [00:07.10] I'm in the trees (trees), I look up (look up)
                        [00:10.81] What you need? (What you need?) Got it up (ooh-ooh)
                        [00:14.32] I don't know why these hoes can't stand me
                        [00:16.44] I guess I'm too demanding
                        [00:17.89] Went ahead and double coat, the candy (candy)
                        [00:20.18] I'm so high, no landing (landing)
                        [00:21.67] Drippin', that glock get steady (steady)
                        [00:23.65] Rockin' that shit, confetti (confetti)
                        [00:25.20] They all let it go on the telly (telly)
                        [00:26.93] They all wanna rub my belly
                        [00:28.34] I got my dawgs out I'm poppin' at the Ritz (at the-)
                        [00:31.66] I got em coming in, shit look like a blitz (look like a-)
                        [00:35.20] She wanna check me up, she wanna check my fit (check my)
                        [00:38.78] I pull up, the Maybach jumpin', shorty better check my hits
                        [00:42.30] I don't know why these hoes can't stand me
                        [00:44.39] I guess I'm too demanding
                        [00:46.86] Private landing, I guess I keep my candy
                        [00:50.04] She super soaker when the beaches sandy
                        [00:53.69] I got her in Yoko, better call me Randy
                        [00:56.89] Diamonds and Margiela, AP canary yellow
                        [00:59.93] She deserve a Patek, cause she one of the members
                        [01:03.90] When it come to Saldava, money not a problem
                        [01:07.46] Turned me to a killer, I just smashed a model
                        [01:11.00] Tiffany come blue, her pussy good and pink
                        [01:14.17] Chicago in the winter time I'm ordering minks
                        [01:17.99] Selling out arenas I just murked the streets
                        [01:21.44] Copped me a brand new castle in the middle east
                        [01:24.60] My bitch sit Indian style when we sit down and eat
                        [01:28.21] I can do this shit one take, but my style ain't free (Pluto)
                        [01:31.69] I don't take hoes on no date unless they got pretty feet (I swear)
                        [01:35.11] Quarter million on her head, quarter million on her head
                        [01:38.52] She mop me down the best, I can't feel my legs
                        [01:42.00] I done sniped off yo hoe, for a crumb of bread
                        [01:45.63] Got racks going out the roof, they bustin through the ceiling
                        [01:49.15] My new bitch she the truth, she showed me a couple million
                        [01:51.80] Is Don here ready like I'm
                        [01:54.22] I'm feelin' stuck (feelin' stuck)
                        [01:55.92] I'm off a bean (yeah), like, what the fuck? (What the fuck?)
                        [01:59.35] I'm in the trees (trees), I look up (look up)
                        [02:02.82] What you need? (What you need?) Got it up (ooh-ooh)
                        [02:06.56] Keep goin', mmm (oh)
                        [02:08.41] Keep goin', keep goin' (mm-hmm)
                        [02:10.39] Keep goin', keep goin'
                        [02:11.75] Mm, keep goin', keep goin'
                        [02:13.58] Mm, keep goin', keep goin'
                        [02:15.20] Mm, go, go
                        [02:16.75] Mm, keep goin', keep goin'
                        [02:18.74] Mm, go
                        [02:21.35] I guess I'm spendin', double cup, I'm leanin' (So good, so good, taste it, talk to me)
                        [02:28.44] Guess I'm spendin', double cup, I'm leanin'
                        [02:33.54] Need you to lean in (lean)
                        [02:37.08] She wanna come this way, uh (come on)
                        [02:38.74] Heat it up, microwave (microwave)
                        [02:40.51] Heat it up, mic, what, what?
                        [02:42.38] She wanna ride my wave
                        [02:44.12] She wanna come this way (she wanna)
                        [02:45.92] She wanna, uh (she wanna), she wanna
                        [02:49.14] She wanna, notice how you're feelin' tonight (so tight)
                        [02:56.96] Oh, it's how you're feelin' tonight
                        [03:02.87] I guess I'm too demanding, I guess I'll keep my candy
                        [03:05.99] (I tried to tell you but you know they been misguiding you)
                        [03:09.88] Just touched down in Miami (in Miami)
                        [03:12.42] I guess I'll keep my candy, I guess I'm too demanding
                        [03:15.62] She wanna ride my wave, she wanna rock my chain
                        [03:19.08] Heat it up, microwave, come on, I'll show you place (come on)
                        [03:22.58] She wanna ride my wave, she wanna rock my chain
                        [03:26.10] Heat it up, microwave, come in, show you my place
                        [03:32.20] I'm feelin' stuck (feelin' stuck)
                        [03:33.96] I'm off a bean (yeah), like, what the fuck? (What the fuck?)
                        [03:37.43] I'm in the trees (trees), I look up (look up)
                        [03:41.36] What you need? (What you need?) Got it up (ooh-ooh)
                        [03:43.92]\s""")
                .tags(Set.of(hiphop)).status(SongStatus.APPROVED).playCount(24)
                .build());

        songRepository.save(Song.builder()
                .artist(toliver).title("No Idea").language("English")
                .coverImageUrl("/images/covers/dontoliver-noidea.webp")
                .audioFileUrl("/audio/noidea.mp3")
                .lyrics("""
                        [00:16.00] I know, I know, I know that you're drunk (yeah)
                        [00:19.88] Tell me what you want after this club (oh)
                        [00:23.74] You know I get nasty (know I get nasty)
                        [00:26.39] Uber ride to my house, I called a taxi (Uber ride to my house, yeah)
                        [00:30.03] I'm picky with my women, I'm deciding (oh)
                        [00:33.68] Call me to your crib and I'm sliding (yeah)
                        [00:37.21] I'm picky with my women, I'm deciding (oh)
                        [00:41.16] Call me to your crib and I'm sliding (call me to your crib and I'm)
                        [00:45.15] First things first let me get that introduction (let me get that intro)
                        [00:48.86] We on a long road to self destruction (self destruction)
                        [00:52.42] You were so in love
                        [00:54.15] You weren't gon' tell me nothing (you were so in love)
                        [00:56.63] Let me get this clear (uh, huh), 'cause I had no idea (yeah)
                        [00:59.72] Feeling like I did too much (much)
                        [01:01.54] I'm feeling like I did too much (much)
                        [01:03.30] Well let's get naughtier (naughtier), yeah I mean naughtier (naughtier)
                        [01:07.10] I'm feeling like I did too much (much)
                        [01:09.01] I'm feeling like I did too much (much)
                        [01:10.82] Yeah, let's party, yeah (party, yeah)
                        [01:13.13] Yeah, I need all of ya (all of ya)
                        [01:15.90] Uh, uh, uh, uh, yeah
                        [01:18.08] Uh, uh, uh, uh, yeah
                        [01:19.77] Uh, uh, uh, uh, yeah
                        [01:21.56] Uh, uh, uh, uh, yeah
                        [01:23.30] Uh, uh, uh, uh, yeah
                        [01:25.23] Uh, uh, uh, uh, yeah
                        [01:27.14] Uh, uh, uh, uh, yeah
                        [01:29.06] Uh, uh, uh, uh, yeah
                        [01:30.19] First things first let me get that introduction
                        [01:33.88] We on a long road to self destruction
                        [01:37.30] You were so in love, you weren't gon' tell me nothing
                        [01:41.39] Let me get this clear 'cause I had no idea
                        [01:44.66] Feeling like I did too much
                        [01:46.44] I'm feeling like I did too much
                        [01:48.39] Well let's get naughtier, yeah I mean naughtier
                        [01:51.99] I'm feeling like I did too much
                        [01:54.03] I'm feeling like I did too much
                        [01:55.70] Yeah, let's party, yeah
                        [01:57.96] Yeah, I need all of ya (all of ya)
                        [02:01.09] Since you've been gone, I've been just okay
                        [02:04.77] I know you mad, you didn't see it my way
                        [02:08.49] Since I've been gone, I've been out of space
                        [02:12.14] I let lil' Shawty, come here, take your place
                        [02:16.00] Ooh, you got it (got it)
                        [02:19.11] You couldn't keep my love, you too exotic (couldn't keep my love, yeah)
                        [02:22.59] You want a paper plane, I don't mind (you want a paper plane, yeah)
                        [02:26.51] I wonder why your girl always smiling (wonder why your girl, yeah)
                        [02:29.66]\s
                        """)
                .tags(Set.of(hiphop, chill)).status(SongStatus.APPROVED).playCount(12)
                .build());

        songRepository.save(Song.builder()
                .artist(theneighbourhood).title("Cry Baby").language("English")
                .coverImageUrl("/images/covers/theneighbourhood-wipedout.jpg")
                .audioFileUrl("/audio/theneighbourhood-crybaby.mp3")
                .lyrics("""
                        [00:20.36] I think I talk too much
                        [00:24.83] I need to listen, baby
                        [00:29.22] I need to listen, baby
                        [00:33.74] I need to listen good
                        [00:38.20] I think I try too hard
                        [00:42.40] How I look, what I do, what I'm sayin'
                        [00:46.41] I spend too much time explainin' myself
                        [00:51.52] I hope there's some time to change it
                        [00:54.43] I can taste it, my heart's breakin', please don't say
                        [00:58.39] That you know, when you know
                        [01:03.28] I can't take it, I'm impatient, tell me, baby
                        [01:07.27] Now I know, you should go
                        [01:11.55] I know I'll fall in love with you, baby
                        [01:17.00] And that's not what I wanna do
                        [01:20.53] I hope you won't ever lie to me
                        [01:24.84] And if you do, I know I won't be your cry baby
                        [01:31.76] I think I worry a lot
                        [01:35.99] I need to take it easy
                        [01:40.48] I've got this anxious feeling
                        [01:43.90] But it goes away for a minute when I'm with you, breathing
                        [01:47.99] I can taste it, my heart's breakin', please don't say
                        [01:51.66] That you know, when you know
                        [01:56.54] I can't take it, I'm impatient, tell me, baby
                        [02:00.49] Now I know, you should go
                        [02:04.89] I know I'll fall in love with you, baby
                        [02:10.43] And that's not what I wanna do
                        [02:13.90] I hope you won't ever lie to me
                        [02:18.16] And if you do, I know I won't be your cry baby
                        [02:23.09] The Sun's coming out but I'm feeling colder
                        [02:31.78] I can't wait 'til the drought is over
                        [02:38.47]\s
                        [03:00.49] I know I'll fall in love with you, baby
                        [03:06.54] Yeah, that's just what I'll do
                        [03:09.40] I hope you won't ever lie to me
                        [03:13.71] And if you do, I know I won't be your cry baby
                        [03:18.29] I know I'll fall in love with you, baby
                        [03:23.71] And that's not what I wanna do
                        [03:27.22] I hope you won't ever lie to me
                        [03:31.40] And if you do, I know I won't be your cry baby
                        [03:35.93] Cry baby, cry baby
                        [03:38.35] I need to cry, baby
                        [03:40.30] Cry baby, cry baby
                        [03:42.62] You need to cry, baby
                        [03:44.72] Cry baby, cry baby
                        [03:47.05] We need to cry
                        [03:49.32] And if we do, I know that would be alright
                        [03:52.76]\s
                        """)
                .tags(Set.of(pop, energetic)).status(SongStatus.APPROVED).playCount(10)
                .build());
        songRepository.save(Song.builder()
                .artist(lanadelray).title("Brooklyn Baby").language("English")
                .coverImageUrl("/images/covers/lanadelray-ultraviolence2.jpg")
                .audioFileUrl("/audio/lanadelrey-brooklynbaby.mp3")
                .lyrics("""
                        [00:07.95] Ta-da-da-da-da-da-da
                        [00:10.16] Ta-da-da-da-da-da-da
                        [00:12.02] Da-da-da-da-da-da-da
                        [00:15.35]\s
                        [00:19.25] They say I'm too young to love you
                        [00:23.73] I don't know what I need
                        [00:28.02] They think I don't understand
                        [00:31.54] The freedom land of the seventies
                        [00:37.00] I think I'm too cool to know ya
                        [00:41.10] You say I'm like the ice, I freeze
                        [00:45.71] I'm churnin' out novels like
                        [00:48.82] Beat poetry on Amphetamines
                        [00:56.43] I say
                        [01:02.25]\s
                        [01:04.99] I say
                        [01:10.78] Well, my boyfriend's in a band
                        [01:14.77] He plays guitar while I sing Lou Reed
                        [01:19.35] I've got feathers in my hair
                        [01:23.80] I get down to Beat poetry
                        [01:28.13] And my jazz collection's rare
                        [01:32.64] I can play most anything
                        [01:36.96] I'm a Brooklyn baby
                        [01:41.59] I'm a Brooklyn baby
                        [01:46.88] Ta-da-da-da-da-da-da
                        [01:49.10] Ta-da-da-da-da-da-da
                        [01:51.39] Pa-ta-da-da-da-da
                        [01:56.26] They say I'm too young to love you
                        [02:00.64] They say I'm too dumb to see
                        [02:04.89] They judge me like a picture book
                        [02:08.09] By the colors, like they forgot to read
                        [02:13.84] I think we're like fire and water
                        [02:18.10] I think we're like the wind and sea
                        [02:22.56] You're burnin' up, I'm coolin' down
                        [02:25.79] You're up, I'm down
                        [02:27.97] You're blind, I see
                        [02:33.29] But I'm free, ooh-ooh
                        [02:41.74] I'm free
                        [02:47.40] Well, my boyfriend's in a band
                        [02:51.31] He plays guitar while I sing Lou Reed
                        [02:55.89] I've got feathers in my hair
                        [03:00.31] I get down to Beat poetry
                        [03:04.62] And my jazz collection's rare
                        [03:09.10] I can play most anything
                        [03:13.43] I'm a Brooklyn baby
                        [03:17.65] I'm a Brooklyn baby
                        [03:23.60] I'm talking about my generation
                        [03:28.02] Talking about that newer nation
                        [03:32.42] And if you don't like it, you can beat it
                        [03:38.05] Beat it, baby
                        [03:41.22] You never liked the way I said it
                        [03:45.16] If you don't get it, then forget it
                        [03:49.70] 'Cause I don't have to fuckin' explain it
                        [03:57.09] And my boyfriend's in a band
                        [04:01.25] He plays guitar while I sing Lou Reed
                        [04:05.88] I've got feathers in my hair
                        [04:10.19] I get high on hydroponic weed
                        [04:14.65] And my jazz collection's rare
                        [04:19.14] I get down to Beat poetry
                        [04:23.44] I'm a Brooklyn baby
                        [04:27.95] I'm a Brooklyn baby
                        [04:32.94] Pa-da-pa-pa, pa-de-da
                        [04:36.89] Te-de-de, da-da-ah
                        [04:41.14] Ooh-ooh, woah
                        [04:45.95]\s
                        [04:50.31] Yeah, my boyfriend's pretty cool
                        [04:54.77] But he's not as cool as me
                        [04:58.92] 'Cause I'm a Brooklyn baby
                        [05:03.32] I'm a Brooklyn baby
                        [05:09.04] Pa-da-da-da-da-da-da
                        [05:11.36] Da-da-da-da-da, baby
                        [05:13.67] Ah-ta-da-da-da-da
                        [05:15.89] Da-da-da-da, baby
                        [05:18.08] Pa-da-da-da-da-da
                        [05:20.12] Pa-pa-da-pa-da, yeah
                        [05:22.62] Yeah, yeah
                        [05:23.91]\s
                        """)
                .tags(Set.of(romantic)).status(SongStatus.APPROVED).playCount(10)
                .build());

        songRepository.save(Song.builder()
                .artist(weeknd).title("My Only Vice (feat. Justice)").language("English")
                .coverImageUrl("/images/covers/grandtheftautoVI-thealbumart.webp")
                .audioFileUrl("/audio/theweeknd,justice-myonlyvice.mp3")
                .lyrics("""
                        [00:12.95] My skin's on fire but I'm patient (Patient, oh)
                        [00:23.71] They know to keep us separated ('Rated, oh)
                        [00:34.56] It always snows when you're around me ('Round me)
                        [00:39.92] And even though we're in your city now
                        [00:45.28] It only makes it more forsaken ('Saken)
                        [00:53.22] Oh-woah, baby, loving you is a lonely ride
                        [01:00.50] You're my bottle, drugs, violet lights
                        [01:06.92] Baby, lovin' you is my only vice
                        [01:11.20] You're my bottle, drugs, all mine
                        [01:15.00] There's a hunger in my heart
                        [01:20.62] And I know you got the key to it all
                        [01:25.86] Baby, lovin' you, lovin' you is my only crime
                        [01:35.94] All the time
                        [01:41.34] All the time
                        [01:46.60] All the time
                        [01:48.84] All the time
                        [01:57.30] All the time
                        [01:59.50]
                        [02:10.34] You make it hard to live a normal life ('Mal life)
                        [02:16.00]
                        [02:21.02] You take advantage but I never fight (Oh yeah)
                        [02:31.94] I'm used to walking through the valley (Valley)
                        [02:37.20] I'm drowning in this neon alley now
                        [02:42.52] I'm tryna feel up on you one last time
                        [02:47.16] Last time, last— oh-woah
                        [02:49.90] Baby, lovin' you is a lonely ride
                        [02:56.28] You're my bottle, drugs, violet lights
                        [03:00.42] Baby, lovin' you is my only vice
                        [03:05.28] You're my bottle, drugs, all mine
                        [03:08.70] There's a hunger in my heart (A hunger in my heart)
                        [03:14.36] And I know you got the key to it all
                        [03:23.20] Baby, lovin' you, lovin' you is my only crime (Lovin' you is my only crime)
                        [03:33.00] All the time
                        [03:38.64] All the time (Set the way)
                        [03:43.90] All the time (Oh-woah, yeah)
                        [03:49.14] All the time (Set the way)
                        [03:54.46] All the time
                        [03:55.64] I was on the run for you (I was on the)
                        [04:01.28] I was on the run for you (I was on the)
                        [04:04.88] I was on the run for you (I was on the)
                        [04:07.66] I was on the run for you, babe
                        [04:09.32] I was on the run for you (I was on the)
                        [04:11.60] I was on the run for you (I was on the)
                        [04:14.58] I was on the run for you (I was on the)
                        [04:17.82] I was on the run for you, babe
                        [04:22.80] (Always) Oh, yeah (Always), hey, uh
                        [04:24.80] I was on the run (I was on the run)
                        [04:28.02] I was on the run for you, babe
                        [04:30.52] (Always) Oh, nah (Always), hey, ayy
                        [04:32.76] I was on the run for you (I was on the run)
                        [04:35.92] I was on the run for you, babe
                        [04:39.50]
                        """)
                .tags(Set.of(pop)).status(SongStatus.APPROVED).playCount(10)
                .build());

        songRepository.save(Song.builder()
                .artist(weeknd).title("Lady Of Namek").language("English")
                .coverImageUrl("/images/covers/aloneatprom-torylanez.jpg")
                .audioFileUrl("/audio/ladyofnamek.aac")
                .lyrics("""
                        [00:02.13] Baby (baby, baby)
                        [00:04.06] I want you to leave but you stay
                        [00:07.35] My brain and my heart ain't the same
                        [00:10.99] So, will I let you in?
                        [00:14.42] As long as you won't do this to me again
                        [00:16.96] Baby (baby, baby)
                        [00:18.37] When I left my heart in your hands
                        [00:21.85] You left me scarred at the dance
                        [00:25.56] Baby, let's not do this again
                        [00:29.30] We're just friends
                        [00:31.97] Picked you up with a smile on my face
                        [00:35.53] Wanted to end the night at my place
                        [00:39.10] We need to, baby (baby)
                        [00:40.98] But I always know how this ends if you gon' play me
                        [00:44.35] Ooh, yeah, baby
                        [00:46.32] Felt like I left out the prom with my date
                        [00:49.60] You didn't read all the signs in my face
                        [00:53.35] That tonight was supposed to be our night (our night)
                        [00:57.41] Yeah, uh
                        [00:58.67] Well, would you look at the time? (look at the time)
                        [01:00.71] I'm racing against it
                        [01:02.56] Your heart to my heart (to my heart)
                        [01:04.48] Come place it against it
                        [01:06.09] I stare at your soul (stare at your soul)
                        [01:07.97] I'm facing temptations (temptations)
                        [01:09.80] I wanna do right, we both want the sensation
                        [01:13.43] So, can we?
                        [01:15.21] Play with the stars tonight?
                        [01:18.42] Can we make them all align?
                        [01:21.59] So what's it gonna be? Yeah
                        [01:25.20] 'Cause tonight's the night, so, baby
                        [01:27.85] Can we? (Can we?)
                        [01:29.55] Play with the stars tonight? (Play with the stars tonight)
                        [01:32.75] Can we make them all align? (Make them all align)
                        [01:36.35] So what's it gonna be? Yeah (what's it gonna be?)
                        [01:39.78] 'Cause tonight's the night, so, baby
                        [01:43.02] She left me back in my room with no trace
                        [01:46.32] Why the fuck'd you come? Just to show face?
                        [01:49.93] It drives me crazy (baby)
                        [01:51.88] It doesn't matter what I do, you still gon' play me
                        [01:55.53] Ooh, baby, how many times have I tried to play it safe?
                        [02:00.60] You wiped the smile up from my face, lil' baby
                        [02:04.22] If you can trust me, we'll be alright
                        [02:07.73] Ooh, yeah
                        [02:09.68] Well, would you look at the time? (The time)
                        [02:11.87] I'm racing against it
                        [02:13.55] Your heart to my heart (to my heart)
                        [02:15.49] Come place it against it
                        [02:17.23] I stare at your soul (stare at your soul)
                        [02:19.07] I'm facing temptations (temptations)
                        [02:20.86] I wanna do right, we both want the sensation
                        [02:24.25] So, can we? (Can we?)
                        [02:26.23] Play with the stars tonight? (Play with the stars tonight)
                        [02:29.75] Can we make them all align? (Make them all align)
                        [02:32.74] So what's it gonna be? Yeah (what's it gonna be?)
                        [02:36.20] 'Cause tonight's the night, so, baby
                        [02:38.76] Can we? (Can we?)
                        [02:40.47] Play with the stars tonight? (Play with the stars tonight)
                        [02:43.61] Can we make them all align? (Make them all align)
                        [02:47.08] So what's it gonna be? Yeah (What's it gonna be?)
                        [02:50.45] 'Cause tonight's the night, so, baby
                        [02:52.81] Baby (baby, baby)
                        [02:55.03] I want you to leave but you stay
                        [02:58.31] My brain and my heart ain't the same
                        [03:01.97] So, will I let you in?
                        [03:05.29] As long as you won't do this to me again
                        [03:07.49]\s
                        """)
                .tags(Set.of(hiphop, electronic)).status(SongStatus.APPROVED).playCount(10)
                .build());

        songReviewRepository.save(SongReview.builder()
                .song(midnightSkyline).reviewer(listenerUser).rating(5)
                .comment("On repeat all week - the bridge gives me chills.")
                .status(ReviewStatus.APPROVED).moderatorNote("Great, on-topic review.")
                .build());

        songReviewRepository.save(SongReview.builder()
                .song(goldenHour).reviewer(listenerUser).rating(4)
                .comment("Lovely production, wish the outro was longer.")
                .status(ReviewStatus.PENDING)
                .build());

        songReviewRepository.save(SongReview.builder()
                .song(neonDrift).reviewer(listenerUser).rating(2)
                .comment("Mix feels muddy on phone speakers.")
                .status(ReviewStatus.REJECTED).moderatorNote("Duplicate of an existing report - handled via support instead.")
                .build());

        log.info("Seeded demo data. Admin login: admin@harmonyx.local / Admin@123");
    }
}

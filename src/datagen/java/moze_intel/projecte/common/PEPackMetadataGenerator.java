package moze_intel.projecte.common;

import moze_intel.projecte.utils.text.IHasTranslationKey;
import net.minecraft.DetectedVersion;
import net.minecraft.data.PackOutput;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;

//From Mekanism's BasePackMetadataGenerator
public class PEPackMetadataGenerator extends PackMetadataGenerator {

	public PEPackMetadataGenerator(PackOutput output, IHasTranslationKey description) {
		super(output);
		//1.21.6+ replaced the numeric pack_format with a (major, minor) PackFormat range.
		//Client resources and server data advance on separate counters (26.3: resources 97.1, data 121.0),
		//so the pack has to advertise one range covering both to stay compatible on either side.
		PackFormat minFormat = null;
		PackFormat maxFormat = null;
		for (PackType packType : PackType.values()) {
			PackFormat version = DetectedVersion.BUILT_IN.packVersion(packType);
			if (minFormat == null || version.compareTo(minFormat) < 0) {
				minFormat = version;
			}
			if (maxFormat == null || version.compareTo(maxFormat) > 0) {
				maxFormat = version;
			}
		}
		//1.21.6+ split the metadata codec per PackType; CLIENT_TYPE still serializes to the shared "pack" section.
		add(PackMetadataSection.CLIENT_TYPE, new PackMetadataSection(
				Component.translatable(description.getTranslationKey()),
				new InclusiveRange<>(minFormat, maxFormat)
		));
	}
}
